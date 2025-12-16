package handler

import (
	"context"
	"net/http"
	"sync"
	"time"

	"github.com/gin-gonic/gin"
	"github.com/mimhus/api-gateway-go/internal/cache"
	"github.com/mimhus/api-gateway-go/internal/config"
	"github.com/mimhus/api-gateway-go/internal/dto"
)

// HealthHandler handles health check endpoints
type HealthHandler struct {
	cfg   *config.Config
	cache *cache.RedisCache
}

// NewHealthHandler creates a new health handler
func NewHealthHandler(cfg *config.Config, cache *cache.RedisCache) *HealthHandler {
	return &HealthHandler{
		cfg:   cfg,
		cache: cache,
	}
}

// Health returns basic health status
func (h *HealthHandler) Health(c *gin.Context) {
	c.JSON(http.StatusOK, dto.HealthResponse{
		Status:    "UP",
		Timestamp: time.Now().Unix(),
	})
}

// Live returns liveness status (for Kubernetes liveness probe)
func (h *HealthHandler) Live(c *gin.Context) {
	c.JSON(http.StatusOK, dto.HealthResponse{
		Status:    "UP",
		Timestamp: time.Now().Unix(),
	})
}

// Ready returns readiness status (for Kubernetes readiness probe)
// Uses goroutines for parallel health checks
func (h *HealthHandler) Ready(c *gin.Context) {
	services := make(map[string]string)
	var mu sync.Mutex
	var wg sync.WaitGroup
	allHealthy := true

	// Check Redis in goroutine
	if h.cache != nil {
		wg.Add(1)
		go func() {
			defer wg.Done()
			ctx, cancel := context.WithTimeout(c.Request.Context(), 2*time.Second)
			defer cancel()

			mu.Lock()
			defer mu.Unlock()
			if err := h.cache.Ping(ctx); err != nil {
				services["redis"] = "DOWN"
				allHealthy = false
			} else {
				services["redis"] = "UP"
			}
		}()
	}

	// Check backend services in parallel goroutines
	servicesToCheck := []string{"authentication", "authorization", "user"}
	for _, svc := range servicesToCheck {
		wg.Add(1)
		go func(serviceName string) {
			defer wg.Done()

			url := h.cfg.GetServiceURL(serviceName)
			if url == "" {
				mu.Lock()
				services[serviceName] = "NOT_CONFIGURED"
				mu.Unlock()
				return
			}

			ctx, cancel := context.WithTimeout(c.Request.Context(), 2*time.Second)
			defer cancel()

			req, _ := http.NewRequestWithContext(ctx, http.MethodGet, url+"/actuator/health", nil)
			client := &http.Client{Timeout: 2 * time.Second}
			resp, err := client.Do(req)

			mu.Lock()
			defer mu.Unlock()

			if err != nil {
				services[serviceName] = "DOWN"
				// Don't fail readiness for optional services
				if serviceName == "authentication" || serviceName == "authorization" {
					allHealthy = false
				}
			} else {
				resp.Body.Close()
				if resp.StatusCode == http.StatusOK {
					services[serviceName] = "UP"
				} else {
					services[serviceName] = "DEGRADED"
				}
			}
		}(svc)
	}

	// Wait for all health checks to complete
	wg.Wait()

	status := "UP"
	httpStatus := http.StatusOK
	if !allHealthy {
		status = "DEGRADED"
		httpStatus = http.StatusServiceUnavailable
	}

	c.JSON(httpStatus, dto.HealthResponse{
		Status:    status,
		Timestamp: time.Now().Unix(),
		Services:  services,
	})
}

// Info returns gateway information
func (h *HealthHandler) Info(c *gin.Context) {
	c.JSON(http.StatusOK, gin.H{
		"name":      "student-platform-api-gateway",
		"version":   "1.0.0",
		"framework": "go-gin",
		"timestamp": time.Now().Unix(),
	})
}
