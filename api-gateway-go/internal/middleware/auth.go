package middleware

import (
	"context"
	"encoding/json"
	"fmt"
	"io"
	"net/http"
	"strings"
	"time"

	"github.com/gin-gonic/gin"
	"github.com/mimhus/api-gateway-go/internal/cache"
	"github.com/mimhus/api-gateway-go/internal/config"
	"github.com/mimhus/api-gateway-go/internal/dto"
	"go.uber.org/zap"
)

const (
	// UserInfoKey Context keys
	UserInfoKey  = "userInfo"
	RequestIDKey = "requestId"

	// AuthorizationHeader Headers
	AuthorizationHeader = "Authorization"
	BearerPrefix        = "Bearer "

	// HeaderUserID User info headers (passed to downstream services)
	HeaderUserID    = "X-User-Id"
	HeaderUsername  = "X-Username"
	HeaderUserEmail = "X-User-Email"
	HeaderUserRoles = "X-User-Roles"
)

// AuthMiddleware handles JWT token validation
type AuthMiddleware struct {
	authServiceURL string
	validatePath   string
	httpClient     *http.Client
	cache          *cache.RedisCache
	logger         *zap.Logger
}

// NewAuthMiddleware creates a new authentication middleware
// Uses HTTP connection pooling for better performance
func NewAuthMiddleware(cfg *config.Config, cache *cache.RedisCache, logger *zap.Logger) *AuthMiddleware {
	// Create custom transport with connection pooling
	transport := &http.Transport{
		MaxIdleConns:        100,
		MaxIdleConnsPerHost: 20,
		MaxConnsPerHost:     100,
		IdleConnTimeout:     90 * time.Second,
	}

	return &AuthMiddleware{
		authServiceURL: cfg.Services.Authentication.URL,
		validatePath:   cfg.Services.Authentication.ValidateEndpoint,
		httpClient: &http.Client{
			Timeout:   cfg.Services.Authentication.Timeout,
			Transport: transport,
		},
		cache:  cache,
		logger: logger,
	}
}

// Handle returns the Gin middleware handler
func (m *AuthMiddleware) Handle() gin.HandlerFunc {
	return func(c *gin.Context) {
		token := m.extractToken(c)
		if token == "" {
			m.logger.Warn("Missing or invalid Authorization header",
				zap.String("path", c.Request.URL.Path))
			abortWithError(c, http.StatusUnauthorized, "Missing or invalid Authorization header")
			return
		}

		// Check cache first
		if cachedResponse, found := m.cache.GetTokenValidation(c.Request.Context(), token); found {
			m.setUserContext(c, cachedResponse)
			c.Next()
			return
		}

		// Validate with auth service
		response, err := m.validateToken(c.Request.Context(), token)
		if err != nil {
			m.logger.Error("Token validation failed", zap.Error(err))
			abortWithError(c, http.StatusServiceUnavailable, "Authentication service unavailable")
			return
		}

		if !response.Valid {
			m.logger.Warn("Invalid token", zap.String("path", c.Request.URL.Path))
			abortWithError(c, http.StatusUnauthorized, "Invalid or expired token")
			return
		}

		// Cache the validation result synchronously to prevent race conditions
		// This ensures revoked tokens are never cached after invalidation
		cacheCtx, cancel := context.WithTimeout(c.Request.Context(), 2*time.Second)
		defer cancel()
		if err := m.cache.CacheTokenValidation(cacheCtx, token, response); err != nil {
			m.logger.Warn("Failed to cache token validation", zap.Error(err))
			// Continue anyway - cache failure shouldn't block the request
		}

		m.setUserContext(c, response)
		m.logger.Debug("Token validated successfully",
			zap.String("userId", response.UserID),
			zap.String("username", response.Username))

		c.Next()
	}
}

func (m *AuthMiddleware) extractToken(c *gin.Context) string {
	authHeader := c.GetHeader(AuthorizationHeader)
	if authHeader == "" {
		return ""
	}

	if !strings.HasPrefix(authHeader, BearerPrefix) {
		return ""
	}

	return strings.TrimPrefix(authHeader, BearerPrefix)
}

func (m *AuthMiddleware) validateToken(ctx context.Context, token string) (*dto.TokenValidationResponse, error) {
	url := m.authServiceURL + m.validatePath

	req, err := http.NewRequestWithContext(ctx, http.MethodPost, url, nil)
	if err != nil {
		return nil, fmt.Errorf("failed to create request: %w", err)
	}

	req.Header.Set(AuthorizationHeader, BearerPrefix+token)
	req.Header.Set("Content-Type", "application/json")

	resp, err := m.httpClient.Do(req)
	if err != nil {
		return nil, fmt.Errorf("failed to call auth service: %w", err)
	}
	defer resp.Body.Close()

	if resp.StatusCode != http.StatusOK {
		body, _ := io.ReadAll(resp.Body)
		return nil, fmt.Errorf("auth service returned %d: %s", resp.StatusCode, string(body))
	}

	var response dto.TokenValidationResponse
	if err := json.NewDecoder(resp.Body).Decode(&response); err != nil {
		return nil, fmt.Errorf("failed to decode response: %w", err)
	}

	return &response, nil
}

func (m *AuthMiddleware) setUserContext(c *gin.Context, response *dto.TokenValidationResponse) {
	userInfo := &dto.UserInfo{
		UserID:    response.UserID,
		Username:  response.Username,
		Email:     response.Email,
		Roles:     response.Roles,
		ExpiresAt: response.ExpiresAt,
	}

	// Set user info in context
	c.Set(UserInfoKey, userInfo)

	// Add headers for downstream services
	c.Request.Header.Set(HeaderUserID, response.UserID)
	c.Request.Header.Set(HeaderUsername, response.Username)
	c.Request.Header.Set(HeaderUserEmail, response.Email)
	c.Request.Header.Set(HeaderUserRoles, strings.Join(response.Roles, ","))
}

// GetUserInfo retrieves user info from context
func GetUserInfo(c *gin.Context) (*dto.UserInfo, bool) {
	value, exists := c.Get(UserInfoKey)
	if !exists {
		return nil, false
	}
	userInfo, ok := value.(*dto.UserInfo)
	return userInfo, ok
}

func abortWithError(c *gin.Context, status int, message string) {
	requestID, _ := c.Get(RequestIDKey)
	c.AbortWithStatusJSON(status, dto.ErrorResponse{
		Status:    status,
		Message:   message,
		Path:      c.Request.URL.Path,
		Timestamp: time.Now().Unix(),
		RequestID: fmt.Sprintf("%v", requestID),
	})
}

// OptionalAuth is like Handle but doesn't abort if no token is present
// Used for routes that accept both authenticated and anonymous users
func (m *AuthMiddleware) OptionalAuth() gin.HandlerFunc {
	return func(c *gin.Context) {
		token := m.extractToken(c)
		if token == "" {
			// No token, continue as anonymous
			c.Next()
			return
		}

		// Try to validate token
		if cachedResponse, found := m.cache.GetTokenValidation(c.Request.Context(), token); found {
			m.setUserContext(c, cachedResponse)
			c.Next()
			return
		}

		response, err := m.validateToken(c.Request.Context(), token)
		if err == nil && response.Valid {
			m.cache.CacheTokenValidation(c.Request.Context(), token, response)
			m.setUserContext(c, response)
		}

		c.Next()
	}
}
