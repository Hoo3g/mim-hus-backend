package middleware

import (
	"fmt"
	"net/http"
	"strconv"
	"strings"
	"sync"
	"time"

	"github.com/gin-gonic/gin"
	"github.com/mimhus/api-gateway-go/internal/cache"
	"github.com/mimhus/api-gateway-go/internal/config"
	"go.uber.org/zap"
)

// RateLimiter provides rate limiting functionality
type RateLimiter struct {
	cfg     *config.RateLimitConfig
	cache   *cache.RedisCache
	logger  *zap.Logger
	local   map[string]*rateLimitEntry
	localMu sync.RWMutex
}

type rateLimitEntry struct {
	count     int
	expiresAt time.Time
}

// NewRateLimiter creates a new rate limiter
// Starts a background goroutine for periodic cleanup of expired entries
func NewRateLimiter(cfg *config.RateLimitConfig, cache *cache.RedisCache, logger *zap.Logger) *RateLimiter {
	rl := &RateLimiter{
		cfg:    cfg,
		cache:  cache,
		logger: logger,
		local:  make(map[string]*rateLimitEntry),
	}

	// Start background cleanup goroutine
	go rl.cleanupExpiredEntries()

	return rl
}

// cleanupExpiredEntries periodically removes expired rate limit entries
// Runs every minute to prevent memory leaks
func (r *RateLimiter) cleanupExpiredEntries() {
	ticker := time.NewTicker(1 * time.Minute)
	defer ticker.Stop()

	for range ticker.C {
		r.localMu.Lock()
		now := time.Now()
		deleted := 0
		for key, entry := range r.local {
			if entry.expiresAt.Before(now) {
				delete(r.local, key)
				deleted++
			}
		}
		r.localMu.Unlock()

		if deleted > 0 {
			r.logger.Debug("Cleaned up expired rate limit entries",
				zap.Int("count", deleted))
		}
	}
}

// Limit returns a rate limiting middleware
func (r *RateLimiter) Limit() gin.HandlerFunc {
	return func(c *gin.Context) {
		if !r.cfg.Enabled {
			c.Next()
			return
		}

		// Get identifier (user ID or IP)
		var identifier string
		if userInfo, exists := GetUserInfo(c); exists {
			identifier = "user:" + userInfo.UserID
		} else {
			identifier = "ip:" + c.ClientIP()
		}

		key := fmt.Sprintf("ratelimit:%s", identifier)

		// Check rate limit
		allowed, remaining, resetAt := r.checkLimit(key)

		// Set rate limit headers
		c.Header("X-RateLimit-Limit", strconv.Itoa(r.cfg.DefaultLimit))
		c.Header("X-RateLimit-Remaining", strconv.Itoa(remaining))
		c.Header("X-RateLimit-Reset", strconv.FormatInt(resetAt, 10))

		if !allowed {
			r.logger.Warn("Rate limit exceeded",
				zap.String("identifier", identifier),
				zap.String("path", c.Request.URL.Path))
			c.Header("Retry-After", strconv.FormatInt(resetAt-time.Now().Unix(), 10))
			abortWithError(c, http.StatusTooManyRequests, "Rate limit exceeded. Please try again later.")
			return
		}

		c.Next()
	}
}

func (r *RateLimiter) checkLimit(key string) (allowed bool, remaining int, resetAt int64) {
	window := time.Duration(r.cfg.WindowSeconds) * time.Second
	now := time.Now()
	resetAt = now.Add(window).Unix()

	// Try local cache first (fallback if Redis is unavailable)
	r.localMu.Lock()
	defer r.localMu.Unlock()

	entry, exists := r.local[key]
	if !exists || entry.expiresAt.Before(now) {
		// New window
		r.local[key] = &rateLimitEntry{
			count:     1,
			expiresAt: now.Add(window),
		}
		return true, r.cfg.DefaultLimit - 1, resetAt
	}

	if entry.count >= r.cfg.DefaultLimit {
		return false, 0, entry.expiresAt.Unix()
	}

	entry.count++
	return true, r.cfg.DefaultLimit - entry.count, entry.expiresAt.Unix()
}

// LimitWithRate returns a rate limiting middleware with custom rate
//
//	format: "100/minute", "1000/hour", "10/second"
func (r *RateLimiter) LimitWithRate(rate string) gin.HandlerFunc {
	limit, window := parseRate(rate)

	return func(c *gin.Context) {
		if !r.cfg.Enabled || limit == 0 {
			c.Next()
			return
		}

		var identifier string
		if userInfo, exists := GetUserInfo(c); exists {
			identifier = "user:" + userInfo.UserID
		} else {
			identifier = "ip:" + c.ClientIP()
		}

		key := fmt.Sprintf("ratelimit:%s:%s", c.Request.URL.Path, identifier)

		allowed, remaining, resetAt := r.checkLimitWithWindow(key, limit, window)

		c.Header("X-RateLimit-Limit", strconv.Itoa(limit))
		c.Header("X-RateLimit-Remaining", strconv.Itoa(remaining))
		c.Header("X-RateLimit-Reset", strconv.FormatInt(resetAt, 10))

		if !allowed {
			r.logger.Warn("Rate limit exceeded",
				zap.String("identifier", identifier),
				zap.String("path", c.Request.URL.Path),
				zap.String("rate", rate))
			abortWithError(c, http.StatusTooManyRequests, "Rate limit exceeded")
			return
		}

		c.Next()
	}
}

func (r *RateLimiter) checkLimitWithWindow(key string, limit int, window time.Duration) (allowed bool, remaining int, resetAt int64) {
	now := time.Now()
	resetAt = now.Add(window).Unix()

	r.localMu.Lock()
	defer r.localMu.Unlock()

	entry, exists := r.local[key]
	if !exists || entry.expiresAt.Before(now) {
		r.local[key] = &rateLimitEntry{
			count:     1,
			expiresAt: now.Add(window),
		}
		return true, limit - 1, resetAt
	}

	if entry.count >= limit {
		return false, 0, entry.expiresAt.Unix()
	}

	entry.count++
	return true, limit - entry.count, entry.expiresAt.Unix()
}

func parseRate(rate string) (limit int, window time.Duration) {
	parts := strings.Split(rate, "/")
	if len(parts) != 2 {
		return 100, time.Minute // default
	}

	limit, _ = strconv.Atoi(parts[0])
	if limit == 0 {
		limit = 100
	}

	switch strings.ToLower(parts[1]) {
	case "second", "s":
		window = time.Second
	case "minute", "m":
		window = time.Minute
	case "hour", "h":
		window = time.Hour
	case "day", "d":
		window = 24 * time.Hour
	default:
		window = time.Minute
	}

	return limit, window
}
