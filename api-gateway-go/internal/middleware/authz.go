package middleware

import (
	"bytes"
	"context"
	"encoding/json"
	"fmt"
	"net/http"
	"time"

	"github.com/gin-gonic/gin"
	"github.com/mimhus/api-gateway-go/internal/cache"
	"github.com/mimhus/api-gateway-go/internal/config"
	"github.com/mimhus/api-gateway-go/internal/dto"
	"go.uber.org/zap"
)

// AuthzMiddleware handles role-based authorization
type AuthzMiddleware struct {
	authzServiceURL     string
	checkPath           string
	permissionCheckPath string
	httpClient          *http.Client
	cache               *cache.RedisCache
	logger              *zap.Logger
}

// NewAuthzMiddleware creates a new authorization middleware
// Uses HTTP connection pooling for better performance
func NewAuthzMiddleware(cfg *config.Config, cache *cache.RedisCache, logger *zap.Logger) *AuthzMiddleware {
	// Create custom transport with connection pooling
	transport := &http.Transport{
		MaxIdleConns:        100,              // Total max idle connections
		MaxIdleConnsPerHost: 20,               // Max idle per host
		IdleConnTimeout:     90 * time.Second, // How long idle connections are kept
		DisableCompression:  false,            // Enable compression
		ForceAttemptHTTP2:   true,             // Enable HTTP/2
	}

	return &AuthzMiddleware{
		authzServiceURL:     cfg.Services.Authorization.URL,
		checkPath:           cfg.Services.Authorization.CheckEndpoint,
		permissionCheckPath: cfg.Services.Authorization.PermissionCheckEndpoint,
		httpClient: &http.Client{
			Timeout:   cfg.Services.Authorization.Timeout,
			Transport: transport,
		},
		cache:  cache,
		logger: logger,
	}
}

// RequireRoles returns middleware that checks if user has any of the required roles
func (m *AuthzMiddleware) RequireRoles(roles ...string) gin.HandlerFunc {
	return func(c *gin.Context) {
		userInfo, exists := GetUserInfo(c)
		if !exists {
			m.logger.Error("User info not found in context")
			abortWithError(c, http.StatusUnauthorized, "Authentication required")
			return
		}

		// Check if user has any of the required roles
		if !userInfo.HasAnyRole(roles) {
			m.logger.Warn("Access denied - insufficient roles",
				zap.String("userId", userInfo.UserID),
				zap.Strings("userRoles", userInfo.Roles),
				zap.Strings("requiredRoles", roles))
			abortWithError(c, http.StatusForbidden, "Access denied: insufficient permissions")
			return
		}

		c.Next()
	}
}

// CheckWithService verifies authorization with the external authorization service
func (m *AuthzMiddleware) CheckWithService() gin.HandlerFunc {
	return func(c *gin.Context) {
		userInfo, exists := GetUserInfo(c)
		if !exists {
			m.logger.Error("User info not found in context")
			abortWithError(c, http.StatusUnauthorized, "Authentication required")
			return
		}

		resource := c.Request.URL.Path
		method := c.Request.Method

		// Check cache first
		if cachedResponse, found := m.cache.GetAuthorization(c.Request.Context(), userInfo.UserID, resource, method); found {
			if !cachedResponse.Authorized {
				abortWithError(c, http.StatusForbidden, "Access denied: "+cachedResponse.Reason)
				return
			}
			c.Next()
			return
		}

		// Check with authorization service
		response, err := m.checkAuthorization(c.Request.Context(), userInfo, resource, method)
		if err != nil {
			m.logger.Error("Authorization check failed", zap.Error(err))
			abortWithError(c, http.StatusServiceUnavailable, "Authorization service unavailable")
			return
		}

		// Cache the result
		if err := m.cache.CacheAuthorization(c.Request.Context(), userInfo.UserID, resource, method, response); err != nil {
			m.logger.Warn("Failed to cache authorization", zap.Error(err))
		}

		if !response.Authorized {
			m.logger.Warn("Access denied",
				zap.String("userId", userInfo.UserID),
				zap.String("resource", resource),
				zap.String("method", method),
				zap.String("reason", response.Reason))
			abortWithError(c, http.StatusForbidden, "Access denied: "+response.Reason)
			return
		}

		m.logger.Info("Access granted",
			zap.String("userId", userInfo.UserID),
			zap.String("resource", resource),
			zap.String("method", method))

		c.Next()
	}
}

// RequirePermission returns middleware that checks if user has the required permission
// This uses permission-based RBAC with Redis caching
// Cache key format: perm:{user_id}:{permission}
func (m *AuthzMiddleware) RequirePermission(permission string) gin.HandlerFunc {
	return func(c *gin.Context) {
		userInfo, exists := GetUserInfo(c)
		if !exists {
			m.logger.Error("User info not found in context")
			abortWithError(c, http.StatusUnauthorized, "Authentication required")
			return
		}

		// STEP 1: Check Redis cache first
		if hasPermission, found := m.cache.GetPermission(c.Request.Context(), userInfo.UserID, permission); found {
			if !hasPermission {
				m.logger.Warn("Access denied (cached)",
					zap.String("userId", userInfo.UserID),
					zap.String("permission", permission))
				abortWithError(c, http.StatusForbidden, fmt.Sprintf("Insufficient permissions: %s required", permission))
				return
			}
			m.logger.Debug("Permission granted (cached)",
				zap.String("userId", userInfo.UserID),
				zap.String("permission", permission))
			c.Next()
			return
		}

		// STEP 2: Cache MISS - Call Authorization Service
		response, err := m.checkPermission(c.Request.Context(), userInfo.UserID, permission)
		if err != nil {
			m.logger.Error("Permission check failed", zap.Error(err))
			abortWithError(c, http.StatusServiceUnavailable, "Authorization service unavailable")
			return
		}

		// STEP 3: Cache the result synchronously to prevent race conditions
		// This ensures revoked permissions are never cached after invalidation
		cacheCtx, cancel := context.WithTimeout(c.Request.Context(), 2*time.Second)
		defer cancel()
		if err := m.cache.CachePermission(cacheCtx, userInfo.UserID, permission, response.HasPermission); err != nil {
			m.logger.Warn("Failed to cache permission", zap.Error(err))
			// Continue anyway - cache failure shouldn't block the request
		}

		// STEP 4: Check result and proceed
		if !response.HasPermission {
			m.logger.Warn("Access denied",
				zap.String("userId", userInfo.UserID),
				zap.String("permission", permission),
				zap.String("reason", response.Reason))
			abortWithError(c, http.StatusForbidden, fmt.Sprintf("Insufficient permissions: %s required", permission))
			return
		}

		m.logger.Debug("Permission granted",
			zap.String("userId", userInfo.UserID),
			zap.String("permission", permission))

		c.Next()
	}
}

func (m *AuthzMiddleware) checkAuthorization(ctx context.Context, userInfo *dto.UserInfo, resource, method string) (*dto.AuthorizationResponse, error) {
	url := m.authzServiceURL + m.checkPath

	reqBody := dto.AuthorizationRequest{
		UserID:   userInfo.UserID,
		Roles:    userInfo.Roles,
		Resource: resource,
		Method:   method,
	}

	jsonBody, err := json.Marshal(reqBody)
	if err != nil {
		return nil, fmt.Errorf("failed to marshal request: %w", err)
	}

	req, err := http.NewRequestWithContext(ctx, http.MethodPost, url, bytes.NewReader(jsonBody))
	if err != nil {
		return nil, fmt.Errorf("failed to create request: %w", err)
	}

	req.Header.Set("Content-Type", "application/json")

	resp, err := m.httpClient.Do(req)
	if err != nil {
		return nil, fmt.Errorf("failed to call authz service: %w", err)
	}
	defer resp.Body.Close()

	if resp.StatusCode != http.StatusOK {
		return nil, fmt.Errorf("authz service returned %d", resp.StatusCode)
	}

	var response dto.AuthorizationResponse
	if err := json.NewDecoder(resp.Body).Decode(&response); err != nil {
		return nil, fmt.Errorf("failed to decode response: %w", err)
	}

	return &response, nil
}

// checkPermission calls the Authorization Service to check if user has permission
// POST {permissionCheckPath}
// Request: {"user_id": "user_123", "permission": "classrooms:read"}
// Response: {"has_permission": true/false, "reason": "..."}
func (m *AuthzMiddleware) checkPermission(ctx context.Context, userID, permission string) (*dto.PermissionCheckResponse, error) {
	url := m.authzServiceURL + m.permissionCheckPath

	reqBody := dto.PermissionCheckRequest{
		UserID:     userID,
		Permission: permission,
	}

	jsonBody, err := json.Marshal(reqBody)
	if err != nil {
		return nil, fmt.Errorf("failed to marshal request: %w", err)
	}

	req, err := http.NewRequestWithContext(ctx, http.MethodPost, url, bytes.NewReader(jsonBody))
	if err != nil {
		return nil, fmt.Errorf("failed to create request: %w", err)
	}

	req.Header.Set("Content-Type", "application/json")

	resp, err := m.httpClient.Do(req)
	if err != nil {
		return nil, fmt.Errorf("failed to call authz service: %w", err)
	}
	defer resp.Body.Close()

	if resp.StatusCode != http.StatusOK {
		return nil, fmt.Errorf("authz service returned %d", resp.StatusCode)
	}

	var response dto.PermissionCheckResponse
	if err := json.NewDecoder(resp.Body).Decode(&response); err != nil {
		return nil, fmt.Errorf("failed to decode response: %w", err)
	}

	return &response, nil
}

// OwnershipCheck middleware verifies the user owns the resource
// This is used together with checkOwnership: true in route config
type OwnershipCheck struct {
	logger *zap.Logger
}

// NewOwnershipCheck creates a new ownership check middleware
func NewOwnershipCheck(logger *zap.Logger) *OwnershipCheck {
	return &OwnershipCheck{logger: logger}
}

// Check verifies that the authenticated user owns the resource
// The ownership is typically verified by the downstream service
// The gateway adds the X-Check-Ownership header for the service to verify
func (o *OwnershipCheck) Check() gin.HandlerFunc {
	return func(c *gin.Context) {
		userInfo, exists := GetUserInfo(c)
		if !exists {
			abortWithError(c, http.StatusUnauthorized, "Authentication required")
			return
		}

		// Admin users bypass ownership check
		if userInfo.HasRole("ROLE_ADMIN") {
			c.Next()
			return
		}

		// Add header for downstream service to verify ownership
		c.Request.Header.Set("X-Check-Ownership", "true")
		c.Request.Header.Set("X-Owner-Id", userInfo.UserID)

		c.Next()
	}
}
