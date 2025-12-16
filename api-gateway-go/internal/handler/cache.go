package handler

import (
	"net/http"

	"github.com/gin-gonic/gin"
	"github.com/mimhus/api-gateway-go/internal/cache"
	"github.com/mimhus/api-gateway-go/internal/dto"
	"go.uber.org/zap"
)

// CacheHandler handles cache management endpoints
type CacheHandler struct {
	cache         *cache.RedisCache
	webhookSecret string
	logger        *zap.Logger
}

// NewCacheHandler creates a new cache handler
func NewCacheHandler(cache *cache.RedisCache, webhookSecret string, logger *zap.Logger) *CacheHandler {
	return &CacheHandler{
		cache:         cache,
		webhookSecret: webhookSecret,
		logger:        logger,
	}
}

// InvalidateUserCache handles POST /internal/cache/invalidate
// Called by Authorization Service when user permissions change
//
// Request body:
//
//	{
//	  "user_id": "user_123",
//	  "secret": "webhook_secret"
//	}
//
// Response:
//
//	{
//	  "success": true
//	}
func (h *CacheHandler) InvalidateUserCache(c *gin.Context) {
	var req dto.CacheInvalidationRequest
	if err := c.ShouldBindJSON(&req); err != nil {
		h.logger.Warn("Invalid cache invalidation request", zap.Error(err))
		c.JSON(http.StatusBadRequest, gin.H{
			"error":   "Invalid request",
			"message": err.Error(),
		})
		return
	}

	// Validate user_id is provided
	if req.UserID == "" {
		c.JSON(http.StatusBadRequest, gin.H{
			"error":   "Invalid request",
			"message": "user_id is required",
		})
		return
	}

	// Validate webhook secret
	if h.webhookSecret != "" && req.Secret != h.webhookSecret {
		h.logger.Warn("Invalid webhook secret for cache invalidation",
			zap.String("userId", req.UserID))
		c.JSON(http.StatusUnauthorized, gin.H{
			"error": "Invalid secret",
		})
		return
	}

	// Invalidate all cache entries for this user using pipelining (more efficient)
	patterns := []string{
		"perm:" + req.UserID + ":*",  // Permission cache: perm:{user_id}:*
		"authz:" + req.UserID + ":*", // Authorization cache: authz:{user_id}:*
	}

	if err := h.cache.InvalidateMultiplePatterns(c.Request.Context(), patterns); err != nil {
		h.logger.Error("Failed to invalidate user cache",
			zap.Error(err),
			zap.String("userId", req.UserID))
		c.JSON(http.StatusInternalServerError, gin.H{
			"error": "Failed to invalidate cache",
		})
		return
	}

	h.logger.Info("User cache invalidated successfully",
		zap.String("userId", req.UserID))

	c.JSON(http.StatusOK, gin.H{
		"success": true,
		"message": "Cache invalidated for user " + req.UserID,
	})
}
