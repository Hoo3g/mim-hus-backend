package routes

import (
	"github.com/gin-gonic/gin"
	"github.com/mimhus/api-gateway-go/internal/cache"
	"github.com/mimhus/api-gateway-go/internal/config"
	"github.com/mimhus/api-gateway-go/internal/handler"
	"github.com/mimhus/api-gateway-go/internal/middleware"
	"github.com/mimhus/api-gateway-go/internal/proxy"
	"go.uber.org/zap"
)

// Router sets up all routes for the gateway
type Router struct {
	cfg             *config.Config
	logger          *zap.Logger
	cache           *cache.RedisCache
	authMiddleware  *middleware.AuthMiddleware
	authzMiddleware *middleware.AuthzMiddleware
	rateLimiter     *middleware.RateLimiter
	circuitBreaker  *middleware.CircuitBreaker
	reverseProxy    *proxy.ReverseProxy
	uploadProxy     *proxy.FileUploadProxy
	healthHandler   *handler.HealthHandler
	cacheHandler    *handler.CacheHandler
}

// NewRouter creates a new router with all dependencies
func NewRouter(
	cfg *config.Config,
	logger *zap.Logger,
	cache *cache.RedisCache,
) *Router {
	// Get webhook secret from config (can be overridden by env: GATEWAY_SERVICES_WEBHOOKSECRET)
	webhookSecret := cfg.Services.WebhookSecret

	return &Router{
		cfg:             cfg,
		logger:          logger,
		cache:           cache,
		authMiddleware:  middleware.NewAuthMiddleware(cfg, cache, logger),
		authzMiddleware: middleware.NewAuthzMiddleware(cfg, cache, logger),
		rateLimiter:     middleware.NewRateLimiter(&cfg.RateLimit, cache, logger),
		circuitBreaker:  middleware.NewCircuitBreaker(&cfg.CircuitBreaker, logger),
		reverseProxy:    proxy.NewReverseProxy(cfg, logger),
		uploadProxy:     proxy.NewFileUploadProxy(cfg, logger),
		healthHandler:   handler.NewHealthHandler(cfg, cache),
		cacheHandler:    handler.NewCacheHandler(cache, webhookSecret, logger),
	}
}

// Setup configures all routes on the given engine
func (r *Router) Setup(engine *gin.Engine) {
	// Global middleware
	engine.Use(middleware.Recovery())
	engine.Use(middleware.RequestID())
	engine.Use(middleware.CORS(&r.cfg.CORS))
	engine.Use(middleware.Logger(r.logger))
	engine.Use(r.rateLimiter.Limit())

	// Health endpoints (no auth)
	engine.GET("/health", r.healthHandler.Health)
	engine.GET("/health/live", r.healthHandler.Live)
	engine.GET("/health/ready", r.healthHandler.Ready)
	engine.GET("/info", r.healthHandler.Info)

	// Internal routes (service-to-service communication)
	// These should be protected by network policies in production
	internal := engine.Group("/internal")
	{
		// Cache invalidation endpoint
		// Called by Authorization Service when user permissions change
		// POST /internal/cache/invalidate
		// Body: {"user_id": "user_123", "secret": "webhook_secret"}
		internal.POST("/cache/invalidate", r.cacheHandler.InvalidateUserCache)
	}

	// Load routes from YAML files in config/routes/ directory
	routesConfig, err := LoadRoutesFromYAML("./config/routes")
	if err != nil {
		r.logger.Fatal("Failed to load routes configuration", zap.Error(err))
	}

	// Setup routes dynamically from YAML
	if err := r.setupRoutesFromConfig(engine, routesConfig); err != nil {
		r.logger.Fatal("Failed to setup routes", zap.Error(err))
	}

	r.logger.Info("Routes loaded successfully",
		zap.Int("routeGroups", len(routesConfig.Routes)))
}

// setupAuthRoutes configures authentication service routes (mostly public)
func (r *Router) setupAuthRoutes(api *gin.RouterGroup) {
	auth := api.Group("/auth")
	{
		// Public routes
		auth.POST("/register", r.rateLimiter.LimitWithRate("10/minute"), r.reverseProxy.ProxyTo("authentication"))
		auth.POST("/login", r.rateLimiter.LimitWithRate("20/minute"), r.reverseProxy.ProxyTo("authentication"))
		auth.POST("/refresh", r.reverseProxy.ProxyTo("authentication"))
		auth.POST("/forgot-password", r.rateLimiter.LimitWithRate("5/minute"), r.reverseProxy.ProxyTo("authentication"))
		auth.POST("/reset-password", r.reverseProxy.ProxyTo("authentication"))
		auth.GET("/verify-email", r.reverseProxy.ProxyTo("authentication"))

		// Protected routes
		auth.POST("/logout", r.authMiddleware.Handle(), r.reverseProxy.ProxyTo("authentication"))
		auth.POST("/change-password", r.authMiddleware.Handle(), r.reverseProxy.ProxyTo("authentication"))
		auth.GET("/me", r.authMiddleware.Handle(), r.reverseProxy.ProxyTo("authentication"))
	}
}

// setupAuthzRoutes configures authorization service routes (roles, permissions, user-roles)
func (r *Router) setupAuthzRoutes(api *gin.RouterGroup) {
	// Role management - Admin only
	roles := api.Group("/roles")
	roles.Use(r.authMiddleware.Handle(), r.authzMiddleware.RequireRoles("ROLE_ADMIN"))
	{
		roles.GET("", r.reverseProxy.ProxyTo("authorization"))
		roles.POST("", r.reverseProxy.ProxyTo("authorization"))
		roles.PUT("/:roleId", r.reverseProxy.ProxyTo("authorization"))
		roles.DELETE("/:roleId", r.reverseProxy.ProxyTo("authorization"))
	}

	// User-Role management - Admin only
	userRoles := api.Group("/user-roles")
	userRoles.Use(r.authMiddleware.Handle(), r.authzMiddleware.RequireRoles("ROLE_ADMIN"))
	{
		userRoles.POST("/assign", r.reverseProxy.ProxyTo("authorization"))
		userRoles.POST("/add-to-users", r.reverseProxy.ProxyTo("authorization"))
		userRoles.GET("/roles/:userId", r.reverseProxy.ProxyTo("authorization"))
		userRoles.DELETE("/remove", r.reverseProxy.ProxyTo("authorization"))
		userRoles.GET("/check", r.reverseProxy.ProxyTo("authorization"))
	}

	// Permission management - Admin only
	permissions := api.Group("/permissions")
	permissions.Use(r.authMiddleware.Handle(), r.authzMiddleware.RequireRoles("ROLE_ADMIN"))
	{
		permissions.POST("/grant", r.reverseProxy.ProxyTo("authorization"))
		permissions.DELETE("/revoke", r.reverseProxy.ProxyTo("authorization"))
		permissions.GET("/role/:roleId", r.reverseProxy.ProxyTo("authorization"))
		permissions.GET("/policies", r.reverseProxy.ProxyTo("authorization"))
	}
}

// setupUserRoutes configures user service routes
func (r *Router) setupUserRoutes(api *gin.RouterGroup) {
	// Tutor routes
	students := api.Group("/students")
	{
		// Public
		students.GET("", r.reverseProxy.ProxyTo("user"))
		students.GET("/search", r.reverseProxy.ProxyTo("user"))
		students.GET("/featured", r.reverseProxy.ProxyTo("user"))
		students.GET("/:id", r.reverseProxy.ProxyTo("user"))

		// Protected
		students.POST("", r.authMiddleware.Handle(), r.authzMiddleware.RequireRoles("ROLE_STUDENT", "ROLE_ADMIN"), r.reverseProxy.ProxyTo("user"))
		students.PUT("/:id", r.authMiddleware.Handle(), r.authzMiddleware.RequireRoles("ROLE_STUDENT", "ROLE_ADMIN"), r.reverseProxy.ProxyTo("user"))
		students.PATCH("/:id", r.authMiddleware.Handle(), r.authzMiddleware.RequireRoles("ROLE_STUDENT", "ROLE_ADMIN"), r.reverseProxy.ProxyTo("user"))
		students.DELETE("/:id", r.authMiddleware.Handle(), r.authzMiddleware.RequireRoles("ROLE_ADMIN"), r.reverseProxy.ProxyTo("user"))
	}

	// Company routes
	companys := api.Group("/companys")
	companys.Use(r.authMiddleware.Handle())
	{
		companys.GET("", r.authzMiddleware.RequireRoles("ROLE_ADMIN"), r.reverseProxy.ProxyTo("user"))
		companys.GET("/:id", r.authzMiddleware.RequireRoles("ROLE_COMPANY", "ROLE_ADMIN"), r.reverseProxy.ProxyTo("user"))
		companys.POST("", r.authzMiddleware.RequireRoles("ROLE_COMPANY", "ROLE_ADMIN"), r.reverseProxy.ProxyTo("user"))
		companys.PUT("/:id", r.authzMiddleware.RequireRoles("ROLE_COMPANY", "ROLE_ADMIN"), r.reverseProxy.ProxyTo("user"))
		companys.DELETE("/:id", r.authzMiddleware.RequireRoles("ROLE_ADMIN"), r.reverseProxy.ProxyTo("user"))
	}

	// Student routes
	students := api.Group("/students")
	students.Use(r.authMiddleware.Handle())
	{
		students.GET("", r.authzMiddleware.RequireRoles("ROLE_ADMIN"), r.reverseProxy.ProxyTo("user"))
		students.GET("/:id", r.authzMiddleware.RequireRoles("ROLE_STUDENT", "ROLE_COMPANY", "ROLE_ADMIN"), r.reverseProxy.ProxyTo("user"))
		students.PUT("/:id", r.authzMiddleware.RequireRoles("ROLE_STUDENT", "ROLE_COMPANY", "ROLE_ADMIN"), r.reverseProxy.ProxyTo("user"))
	}

	// User profile routes
	users := api.Group("/users")
	users.Use(r.authMiddleware.Handle())
	{
		users.GET("/me", r.reverseProxy.ProxyTo("user"))
		users.PUT("/me", r.reverseProxy.ProxyTo("user"))
		users.GET("/:id", r.authzMiddleware.RequireRoles("ROLE_ADMIN"), r.reverseProxy.ProxyTo("user"))
	}
}

// setupClassroomRoutes configures classroom service routes
func (r *Router) setupClassroomRoutes(api *gin.RouterGroup) {
	classrooms := api.Group("/classrooms")
	{
		// Public - Browse classrooms
		classrooms.GET("", r.circuitBreaker.Wrap("classroom"), r.reverseProxy.ProxyTo("classroom"))
		classrooms.GET("/featured", r.circuitBreaker.Wrap("classroom"), r.reverseProxy.ProxyTo("classroom"))
		classrooms.GET("/categories", r.circuitBreaker.Wrap("classroom"), r.reverseProxy.ProxyTo("classroom"))
		classrooms.GET("/:id", r.circuitBreaker.Wrap("classroom"), r.reverseProxy.ProxyTo("classroom"))

		// Protected - Create classroom (student only)
		classrooms.POST("",
			r.authMiddleware.Handle(),
			r.authzMiddleware.RequireRoles("ROLE_STUDENT", "ROLE_ADMIN"),
			r.circuitBreaker.Wrap("classroom"),
			r.reverseProxy.ProxyTo("classroom"))

		// Protected - Update classroom (owner or admin)
		classrooms.PUT("/:id",
			r.authMiddleware.Handle(),
			r.authzMiddleware.RequireRoles("ROLE_STUDENT", "ROLE_ADMIN"),
			r.circuitBreaker.Wrap("classroom"),
			r.reverseProxy.ProxyTo("classroom"))

		classrooms.PATCH("/:id",
			r.authMiddleware.Handle(),
			r.authzMiddleware.RequireRoles("ROLE_STUDENT", "ROLE_ADMIN"),
			r.circuitBreaker.Wrap("classroom"),
			r.reverseProxy.ProxyTo("classroom"))

		classrooms.DELETE("/:id",
			r.authMiddleware.Handle(),
			r.authzMiddleware.RequireRoles("ROLE_STUDENT", "ROLE_ADMIN"),
			r.circuitBreaker.Wrap("classroom"),
			r.reverseProxy.ProxyTo("classroom"))

		// Publish/Unpublish
		classrooms.POST("/:id/publish",
			r.authMiddleware.Handle(),
			r.authzMiddleware.RequireRoles("ROLE_STUDENT", "ROLE_ADMIN"),
			r.reverseProxy.ProxyTo("classroom"))

		// Settings
		classrooms.GET("/:id/settings",
			r.authMiddleware.Handle(),
			r.authzMiddleware.RequireRoles("ROLE_STUDENT", "ROLE_ADMIN"),
			r.reverseProxy.ProxyTo("classroom"))

		classrooms.PUT("/:id/settings",
			r.authMiddleware.Handle(),
			r.authzMiddleware.RequireRoles("ROLE_STUDENT", "ROLE_ADMIN"),
			r.reverseProxy.ProxyTo("classroom"))
	}

	// Tutor's classroom dashboard
	student := api.Group("/student")
	student.Use(r.authMiddleware.Handle(), r.authzMiddleware.RequireRoles("ROLE_STUDENT", "ROLE_ADMIN"))
	{
		student.GET("/classrooms", r.reverseProxy.ProxyTo("classroom"))
		student.GET("/classrooms/:id/students", r.reverseProxy.ProxyTo("enrollment"))
	}
}

// setupContentRoutes configures content/lesson routes
func (r *Router) setupContentRoutes(api *gin.RouterGroup) {
	// Use :id to match classroom routes parameter name
	lessons := api.Group("/classrooms/:id/lessons")
	{
		// Public - List lessons (limited preview)
		lessons.GET("", r.reverseProxy.ProxyTo("content"))

		// Protected - View full lesson (enrolled students or owner)
		lessons.GET("/:lessonId",
			r.authMiddleware.Handle(),
			r.authzMiddleware.RequireRoles("ROLE_STUDENT", "ROLE_STUDENT", "ROLE_ADMIN"),
			r.reverseProxy.ProxyTo("content"))

		lessons.GET("/:lessonId/video",
			r.authMiddleware.Handle(),
			r.authzMiddleware.RequireRoles("ROLE_STUDENT", "ROLE_STUDENT", "ROLE_ADMIN"),
			r.reverseProxy.StreamProxy("content"))

		// Protected - Manage lessons (student/owner)
		lessons.POST("",
			r.authMiddleware.Handle(),
			r.authzMiddleware.RequireRoles("ROLE_STUDENT", "ROLE_ADMIN"),
			r.reverseProxy.ProxyTo("content"))

		lessons.PUT("/:lessonId",
			r.authMiddleware.Handle(),
			r.authzMiddleware.RequireRoles("ROLE_STUDENT", "ROLE_ADMIN"),
			r.reverseProxy.ProxyTo("content"))

		lessons.DELETE("/:lessonId",
			r.authMiddleware.Handle(),
			r.authzMiddleware.RequireRoles("ROLE_STUDENT", "ROLE_ADMIN"),
			r.reverseProxy.ProxyTo("content"))

		// Upload content
		lessons.POST("/:lessonId/upload",
			r.authMiddleware.Handle(),
			r.authzMiddleware.RequireRoles("ROLE_STUDENT", "ROLE_ADMIN"),
			r.uploadProxy.Upload("storage", 500*1024*1024, nil)) // 500MB
	}
}

// setupQuizRoutes configures quiz routes
func (r *Router) setupQuizRoutes(api *gin.RouterGroup) {
	// Use :id to match classroom routes parameter name
	quizzes := api.Group("/classrooms/:id/quizzes")
	quizzes.Use(r.authMiddleware.Handle())
	{
		// Student - Take quizzes
		quizzes.GET("",
			r.authzMiddleware.RequireRoles("ROLE_STUDENT", "ROLE_STUDENT", "ROLE_ADMIN"),
			r.reverseProxy.ProxyTo("quiz"))

		quizzes.GET("/:quizId",
			r.authzMiddleware.RequireRoles("ROLE_STUDENT", "ROLE_STUDENT", "ROLE_ADMIN"),
			r.reverseProxy.ProxyTo("quiz"))

		quizzes.POST("/:quizId/submit",
			r.authzMiddleware.RequireRoles("ROLE_STUDENT"),
			r.reverseProxy.ProxyTo("quiz"))

		quizzes.GET("/:quizId/results",
			r.authzMiddleware.RequireRoles("ROLE_STUDENT", "ROLE_STUDENT", "ROLE_ADMIN"),
			r.reverseProxy.ProxyTo("quiz"))

		// Tutor - Manage quizzes
		quizzes.POST("",
			r.authzMiddleware.RequireRoles("ROLE_STUDENT", "ROLE_ADMIN"),
			r.reverseProxy.ProxyTo("quiz"))

		quizzes.PUT("/:quizId",
			r.authzMiddleware.RequireRoles("ROLE_STUDENT", "ROLE_ADMIN"),
			r.reverseProxy.ProxyTo("quiz"))

		quizzes.DELETE("/:quizId",
			r.authzMiddleware.RequireRoles("ROLE_STUDENT", "ROLE_ADMIN"),
			r.reverseProxy.ProxyTo("quiz"))

		quizzes.GET("/:quizId/analytics",
			r.authzMiddleware.RequireRoles("ROLE_STUDENT", "ROLE_ADMIN"),
			r.reverseProxy.ProxyTo("quiz"))
	}
}

// setupEnrollmentRoutes configures enrollment routes
func (r *Router) setupEnrollmentRoutes(api *gin.RouterGroup) {
	// Enroll in classroom - use :id to match classroom routes
	api.POST("/classrooms/:id/enroll",
		r.authMiddleware.Handle(),
		r.authzMiddleware.RequireRoles("ROLE_STUDENT", "ROLE_COMPANY"),
		r.reverseProxy.ProxyTo("enrollment"))

	// User's enrollments
	enrollments := api.Group("/enrollments")
	enrollments.Use(r.authMiddleware.Handle())
	{
		enrollments.GET("", r.reverseProxy.ProxyTo("enrollment"))
		enrollments.GET("/:id", r.reverseProxy.ProxyTo("enrollment"))
	}
}

// setupPaymentRoutes configures payment routes
func (r *Router) setupPaymentRoutes(api *gin.RouterGroup) {
	payments := api.Group("/payments")
	{
		// Public - Payment callbacks
		payments.GET("/callback", r.reverseProxy.ProxyTo("payment"))
		payments.POST("/callback", r.reverseProxy.ProxyTo("payment"))
		payments.GET("/callback/vnpay", r.reverseProxy.ProxyTo("payment"))
		payments.POST("/callback/momo", r.reverseProxy.ProxyTo("payment"))

		// Protected - User payments
		payments.POST("/checkout",
			r.authMiddleware.Handle(),
			r.authzMiddleware.RequireRoles("ROLE_STUDENT", "ROLE_COMPANY"),
			r.reverseProxy.ProxyTo("payment"))

		payments.GET("/history",
			r.authMiddleware.Handle(),
			r.reverseProxy.ProxyTo("payment"))

		payments.GET("/:id",
			r.authMiddleware.Handle(),
			r.reverseProxy.ProxyTo("payment"))
	}

	// Orders
	orders := api.Group("/orders")
	orders.Use(r.authMiddleware.Handle())
	{
		orders.GET("", r.reverseProxy.ProxyTo("order"))
		orders.GET("/:id", r.reverseProxy.ProxyTo("order"))
		orders.POST("", r.reverseProxy.ProxyTo("order"))
	}
}

// setupPayoutRoutes configures payout routes for students
func (r *Router) setupPayoutRoutes(api *gin.RouterGroup) {
	// Tutor earnings
	student := api.Group("/student")
	student.Use(r.authMiddleware.Handle(), r.authzMiddleware.RequireRoles("ROLE_STUDENT"))
	{
		student.GET("/earnings", r.reverseProxy.ProxyTo("payout"))
		student.GET("/earnings/history", r.reverseProxy.ProxyTo("payout"))
		student.GET("/payouts", r.reverseProxy.ProxyTo("payout"))
		student.GET("/bank-account", r.reverseProxy.ProxyTo("payout"))
		student.PUT("/bank-account", r.reverseProxy.ProxyTo("payout"))
	}

	// Admin payout management
	admin := api.Group("/admin/payouts")
	admin.Use(r.authMiddleware.Handle(), r.authzMiddleware.RequireRoles("ROLE_ADMIN"))
	{
		admin.GET("", r.reverseProxy.ProxyTo("payout"))
		admin.POST("", r.reverseProxy.ProxyTo("payout"))
		admin.POST("/:id/approve", r.reverseProxy.ProxyTo("payout"))
		admin.POST("/:id/reject", r.reverseProxy.ProxyTo("payout"))
	}
}

// setupStorageRoutes configures file upload routes
func (r *Router) setupStorageRoutes(api *gin.RouterGroup) {
	upload := api.Group("/upload")
	upload.Use(r.authMiddleware.Handle())
	{
		upload.POST("/video",
			r.authzMiddleware.RequireRoles("ROLE_STUDENT", "ROLE_ADMIN"),
			r.uploadProxy.Upload("storage", 500*1024*1024, nil)) // 500MB

		upload.POST("/document",
			r.authzMiddleware.RequireRoles("ROLE_STUDENT", "ROLE_ADMIN"),
			r.uploadProxy.Upload("storage", 50*1024*1024, nil)) // 50MB

		upload.POST("/image",
			r.uploadProxy.Upload("storage", 10*1024*1024, nil)) // 10MB
	}
}

// setupNotificationRoutes configures notification routes
func (r *Router) setupNotificationRoutes(api *gin.RouterGroup) {
	notifications := api.Group("/notifications")
	notifications.Use(r.authMiddleware.Handle())
	{
		notifications.GET("", r.reverseProxy.ProxyTo("notification"))
		notifications.GET("/:id", r.reverseProxy.ProxyTo("notification"))
		notifications.PUT("/:id/read", r.reverseProxy.ProxyTo("notification"))
		notifications.PUT("/read-all", r.reverseProxy.ProxyTo("notification"))
		notifications.DELETE("/:id", r.reverseProxy.ProxyTo("notification"))

		// Notification preferences
		notifications.GET("/preferences", r.reverseProxy.ProxyTo("notification"))
		notifications.PUT("/preferences", r.reverseProxy.ProxyTo("notification"))
	}
}

// setupAnalyticsRoutes configures analytics routes
func (r *Router) setupAnalyticsRoutes(api *gin.RouterGroup) {
	// Tutor analytics
	api.GET("/student/analytics",
		r.authMiddleware.Handle(),
		r.authzMiddleware.RequireRoles("ROLE_STUDENT"),
		r.reverseProxy.ProxyTo("analytics"))

	api.GET("/student/analytics/revenue",
		r.authMiddleware.Handle(),
		r.authzMiddleware.RequireRoles("ROLE_STUDENT"),
		r.reverseProxy.ProxyTo("analytics"))

	// Admin analytics
	admin := api.Group("/admin/analytics")
	admin.Use(r.authMiddleware.Handle(), r.authzMiddleware.RequireRoles("ROLE_ADMIN"))
	{
		admin.GET("", r.reverseProxy.ProxyTo("analytics"))
		admin.GET("/users", r.reverseProxy.ProxyTo("analytics"))
		admin.GET("/revenue", r.reverseProxy.ProxyTo("analytics"))
		admin.GET("/classrooms", r.reverseProxy.ProxyTo("analytics"))
	}
}
