package proxy

import (
	"fmt"
	"io"
	"net/http"
	"strconv"
	"time"

	"github.com/gin-gonic/gin"
	"github.com/mimhus/api-gateway-go/internal/config"
	"github.com/mimhus/api-gateway-go/internal/dto"
	"github.com/mimhus/api-gateway-go/internal/middleware"
	"go.uber.org/zap"
)

// FileUploadProxy handles file upload proxying with size limits
type FileUploadProxy struct {
	cfg    *config.Config
	logger *zap.Logger
}

// NewFileUploadProxy creates a new file upload proxy
func NewFileUploadProxy(cfg *config.Config, logger *zap.Logger) *FileUploadProxy {
	return &FileUploadProxy{
		cfg:    cfg,
		logger: logger,
	}
}

// Upload handles file uploads with size validation
func (p *FileUploadProxy) Upload(serviceName string, maxSizeBytes int64, allowedTypes []string) gin.HandlerFunc {
	return func(c *gin.Context) {
		// Check content length
		contentLength := c.Request.ContentLength
		if contentLength > maxSizeBytes {
			p.logger.Warn("File too large",
				zap.Int64("size", contentLength),
				zap.Int64("maxSize", maxSizeBytes))
			c.JSON(http.StatusRequestEntityTooLarge, dto.ErrorResponse{
				Status:    http.StatusRequestEntityTooLarge,
				Message:   fmt.Sprintf("File size exceeds maximum allowed size of %d bytes", maxSizeBytes),
				Path:      c.Request.URL.Path,
				Timestamp: time.Now().Unix(),
			})
			return
		}

		// Limit body size
		c.Request.Body = http.MaxBytesReader(c.Writer, c.Request.Body, maxSizeBytes)

		// Get service URL
		serviceURL := p.cfg.GetServiceURL(serviceName)
		if serviceURL == "" {
			c.JSON(http.StatusBadGateway, dto.ErrorResponse{
				Status:    http.StatusBadGateway,
				Message:   "Storage service not configured",
				Path:      c.Request.URL.Path,
				Timestamp: time.Now().Unix(),
			})
			return
		}

		// Create proxy request
		targetURL := serviceURL + c.Request.URL.Path
		if c.Request.URL.RawQuery != "" {
			targetURL += "?" + c.Request.URL.RawQuery
		}

		proxyReq, err := http.NewRequestWithContext(
			c.Request.Context(),
			c.Request.Method,
			targetURL,
			c.Request.Body,
		)
		if err != nil {
			p.logger.Error("Failed to create proxy request", zap.Error(err))
			c.JSON(http.StatusInternalServerError, dto.ErrorResponse{
				Status:    http.StatusInternalServerError,
				Message:   "Failed to process upload",
				Path:      c.Request.URL.Path,
				Timestamp: time.Now().Unix(),
			})
			return
		}

		// Copy headers
		for key, values := range c.Request.Header {
			for _, value := range values {
				proxyReq.Header.Add(key, value)
			}
		}

		// Add user info headers
		if userInfo, exists := middleware.GetUserInfo(c); exists {
			proxyReq.Header.Set("X-User-Id", userInfo.UserID)
			proxyReq.Header.Set("X-Username", userInfo.Username)
		}

		// Add request ID
		if requestID, exists := c.Get(middleware.RequestIDKey); exists {
			proxyReq.Header.Set("X-Request-ID", requestID.(string))
		}

		// Add classroom ID if present
		if classroomID := c.Param("classroomId"); classroomID != "" {
			proxyReq.Header.Set("X-Classroom-Id", classroomID)
		}

		// Add lesson ID if present
		if lessonID := c.Param("lessonId"); lessonID != "" {
			proxyReq.Header.Set("X-Lesson-Id", lessonID)
		}

		// Set content length if known
		if contentLength > 0 {
			proxyReq.ContentLength = contentLength
		}

		// Use longer timeout for uploads
		timeout := p.cfg.GetServiceTimeout(serviceName)
		client := &http.Client{
			Timeout: timeout,
		}

		p.logger.Info("Proxying file upload",
			zap.String("service", serviceName),
			zap.String("path", c.Request.URL.Path),
			zap.Int64("contentLength", contentLength))

		resp, err := client.Do(proxyReq)
		if err != nil {
			p.logger.Error("File upload proxy failed",
				zap.String("service", serviceName),
				zap.Error(err))
			c.JSON(http.StatusBadGateway, dto.ErrorResponse{
				Status:    http.StatusBadGateway,
				Message:   "Storage service unavailable",
				Path:      c.Request.URL.Path,
				Timestamp: time.Now().Unix(),
			})
			return
		}
		defer resp.Body.Close()

		// Copy response headers
		for key, values := range resp.Header {
			for _, value := range values {
				c.Header(key, value)
			}
		}

		c.Status(resp.StatusCode)

		// Stream response
		io.Copy(c.Writer, resp.Body)

		p.logger.Info("File upload completed",
			zap.String("service", serviceName),
			zap.Int("status", resp.StatusCode))
	}
}

// ParseFileSize parses a file size string (e.g., "500MB", "1GB") to bytes
func ParseFileSize(size string) int64 {
	if size == "" {
		return 100 * 1024 * 1024 // default 100MB
	}

	// Try to parse as number (bytes)
	if bytes, err := strconv.ParseInt(size, 10, 64); err == nil {
		return bytes
	}

	// Parse with suffix
	var multiplier int64 = 1
	var numStr string

	if len(size) >= 2 {
		suffix := size[len(size)-2:]
		switch suffix {
		case "KB", "kb":
			multiplier = 1024
			numStr = size[:len(size)-2]
		case "MB", "mb":
			multiplier = 1024 * 1024
			numStr = size[:len(size)-2]
		case "GB", "gb":
			multiplier = 1024 * 1024 * 1024
			numStr = size[:len(size)-2]
		default:
			// Try single character suffix
			switch size[len(size)-1] {
			case 'K', 'k':
				multiplier = 1024
				numStr = size[:len(size)-1]
			case 'M', 'm':
				multiplier = 1024 * 1024
				numStr = size[:len(size)-1]
			case 'G', 'g':
				multiplier = 1024 * 1024 * 1024
				numStr = size[:len(size)-1]
			case 'B', 'b':
				numStr = size[:len(size)-1]
			default:
				numStr = size
			}
		}
	} else {
		numStr = size
	}

	num, err := strconv.ParseFloat(numStr, 64)
	if err != nil {
		return 100 * 1024 * 1024 // default 100MB
	}

	return int64(num * float64(multiplier))
}
