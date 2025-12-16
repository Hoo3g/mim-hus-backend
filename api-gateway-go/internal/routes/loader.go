package routes

import (
	"fmt"
	"os"
	"strings"

	"github.com/gin-gonic/gin"
	"github.com/mimhus/api-gateway-go/internal/dto"
	"go.uber.org/zap"
	"gopkg.in/yaml.v3"
)

// LoadRoutesFromYAML reads and parses routes from multiple YAML files in a directory
func LoadRoutesFromYAML(path string) (*dto.RoutesConfig, error) {
	// Check if path is a directory or file
	info, err := os.Stat(path)
	if err != nil {
		return nil, fmt.Errorf("failed to stat routes path: %w", err)
	}

	var allRoutes []dto.RouteGroup

	if info.IsDir() {
		// Load all .yaml files from directory
		files, err := os.ReadDir(path)
		if err != nil {
			return nil, fmt.Errorf("failed to read routes directory: %w", err)
		}

		for _, file := range files {
			if file.IsDir() || !strings.HasSuffix(file.Name(), ".yaml") && !strings.HasSuffix(file.Name(), ".yml") {
				continue
			}

			filePath := path + "/" + file.Name()
			routes, err := loadSingleFile(filePath)
			if err != nil {
				return nil, fmt.Errorf("failed to load %s: %w", file.Name(), err)
			}
			allRoutes = append(allRoutes, routes...)
		}
	} else {
		// Load single file
		routes, err := loadSingleFile(path)
		if err != nil {
			return nil, err
		}
		allRoutes = routes
	}

	return &dto.RoutesConfig{Routes: allRoutes}, nil
}

// loadSingleFile loads routes from a single YAML file
func loadSingleFile(path string) ([]dto.RouteGroup, error) {
	data, err := os.ReadFile(path)
	if err != nil {
		return nil, fmt.Errorf("failed to read file: %w", err)
	}

	var routes []dto.RouteGroup
	if err := yaml.Unmarshal(data, &routes); err != nil {
		return nil, fmt.Errorf("failed to parse YAML: %w", err)
	}

	return routes, nil
}

// setupRoutesFromConfig dynamically sets up routes based on YAML configuration
func (r *Router) setupRoutesFromConfig(engine *gin.Engine, config *dto.RoutesConfig) error {
	api := engine.Group("/")

	for _, group := range config.Routes {
		if err := r.setupRouteGroup(api, group); err != nil {
			return fmt.Errorf("failed to setup route group %s: %w", group.Path, err)
		}
	}

	return nil
}

// setupRouteGroup sets up a route group and its nested routes
func (r *Router) setupRouteGroup(company *gin.RouterGroup, group dto.RouteGroup) error {
	// Create route group
	routeGroup := company.Group(group.Path)

	// Apply group-level middleware
	if group.Auth {
		routeGroup.Use(r.authMiddleware.Handle())
	}
	if len(group.Roles) > 0 {
		routeGroup.Use(r.authzMiddleware.RequireRoles(group.Roles...))
	}
	if group.Permission != "" {
		routeGroup.Use(r.authzMiddleware.RequirePermission(group.Permission))
	}
	if group.RateLimit != "" {
		routeGroup.Use(r.rateLimiter.LimitWithRate(group.RateLimit))
	}
	if group.CircuitBreaker {
		service := group.Service
		if service == "" && len(group.Routes) > 0 {
			service = group.Routes[0].Service
		}
		if service != "" {
			routeGroup.Use(r.circuitBreaker.Wrap(service))
		}
	}

	// Register group-level route if method is specified
	if group.Method != "" {
		groupAsRoute := dto.RouteConfig{
			Service:        group.Service,
			Auth:           group.Auth,
			Roles:          group.Roles,
			Permission:     group.Permission,
			RateLimit:      group.RateLimit,
			CircuitBreaker: group.CircuitBreaker,
			Public:         group.Public,
		}
		if err := r.registerRoute(routeGroup, "", group.Method, group.Service, groupAsRoute); err != nil {
			return err
		}
	}

	// Register nested routes
	for _, route := range group.Routes {
		// Merge group and route config
		mergedRoute := r.mergeRouteConfig(group, route)

		if err := r.registerRoute(routeGroup, route.Path, route.Method, mergedRoute.Service, mergedRoute); err != nil {
			return fmt.Errorf("failed to register route %s %s: %w", route.Method, route.Path, err)
		}
	}

	return nil
}

// mergeRouteConfig merges group-level and route-level configuration
func (r *Router) mergeRouteConfig(group dto.RouteGroup, route dto.RouteConfig) dto.RouteConfig {
	merged := route

	// Inherit service if not specified
	if merged.Service == "" {
		merged.Service = group.Service
	}

	// Inherit auth if not specified
	if !merged.Auth && group.Auth {
		merged.Auth = group.Auth
	}

	// Inherit roles if not specified
	if len(merged.Roles) == 0 && len(group.Roles) > 0 {
		merged.Roles = group.Roles
	}

	// Inherit permission if not specified
	if merged.Permission == "" {
		merged.Permission = group.Permission
	}

	// Inherit rate limit if not specified
	if merged.RateLimit == "" {
		merged.RateLimit = group.RateLimit
	}

	// Inherit circuit breaker if not specified
	if !merged.CircuitBreaker && group.CircuitBreaker {
		merged.CircuitBreaker = group.CircuitBreaker
	}

	return merged
}

// registerRoute registers a single route with appropriate middleware
func (r *Router) registerRoute(group *gin.RouterGroup, path, method, service string, config dto.RouteConfig) error {
	var handlers []gin.HandlerFunc

	// Skip if public route and group already has auth
	if !config.Public {
		// Add auth middleware if needed
		if config.Auth {
			handlers = append(handlers, r.authMiddleware.Handle())
		}

		// Add authorization middleware
		if len(config.Roles) > 0 {
			handlers = append(handlers, r.authzMiddleware.RequireRoles(config.Roles...))
		}
		if config.Permission != "" {
			handlers = append(handlers, r.authzMiddleware.RequirePermission(config.Permission))
		}
	}

	// Add rate limiter if specified
	if config.RateLimit != "" {
		handlers = append(handlers, r.rateLimiter.LimitWithRate(config.RateLimit))
	}

	// Add circuit breaker if specified
	if config.CircuitBreaker && service != "" {
		handlers = append(handlers, r.circuitBreaker.Wrap(service))
	}

	// Add proxy handler
	if config.Upload {
		// File upload proxy
		maxSize := r.parseFileSize(config.MaxFileSize)
		handlers = append(handlers, r.uploadProxy.Upload(service, maxSize, nil))
	} else if config.Stream {
		// Streaming proxy
		handlers = append(handlers, r.reverseProxy.StreamProxy(service))
	} else {
		// Regular proxy
		handlers = append(handlers, r.reverseProxy.ProxyTo(service))
	}

	// Register route
	method = strings.ToUpper(method)
	switch method {
	case "GET":
		group.GET(path, handlers...)
	case "POST":
		group.POST(path, handlers...)
	case "PUT":
		group.PUT(path, handlers...)
	case "PATCH":
		group.PATCH(path, handlers...)
	case "DELETE":
		group.DELETE(path, handlers...)
	default:
		return fmt.Errorf("unsupported HTTP method: %s", method)
	}

	r.logger.Debug("Registered route",
		zap.String("method", method),
		zap.String("path", path),
		zap.String("service", service))

	return nil
}

// parseFileSize converts file size string to bytes
func (r *Router) parseFileSize(sizeStr string) int64 {
	if sizeStr == "" {
		return 10 * 1024 * 1024 // Default 10MB
	}

	sizeStr = strings.ToUpper(sizeStr)
	multiplier := int64(1)

	if strings.HasSuffix(sizeStr, "GB") {
		multiplier = 1024 * 1024 * 1024
		sizeStr = strings.TrimSuffix(sizeStr, "GB")
	} else if strings.HasSuffix(sizeStr, "MB") {
		multiplier = 1024 * 1024
		sizeStr = strings.TrimSuffix(sizeStr, "MB")
	} else if strings.HasSuffix(sizeStr, "KB") {
		multiplier = 1024
		sizeStr = strings.TrimSuffix(sizeStr, "KB")
	}

	var size int64
	fmt.Sscanf(sizeStr, "%d", &size)
	return size * multiplier
}
