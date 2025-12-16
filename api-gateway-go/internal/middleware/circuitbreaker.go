package middleware

import (
	"net/http"
	"sync"
	"time"

	"github.com/gin-gonic/gin"
	"github.com/mimhus/api-gateway-go/internal/config"
	"go.uber.org/zap"
)

// CircuitState represents the state of a circuit breaker
type CircuitState int

const (
	StateClosed CircuitState = iota
	StateOpen
	StateHalfOpen
)

func (s CircuitState) String() string {
	switch s {
	case StateClosed:
		return "closed"
	case StateOpen:
		return "open"
	case StateHalfOpen:
		return "half-open"
	default:
		return "unknown"
	}
}

// CircuitBreaker implements the circuit breaker pattern
type CircuitBreaker struct {
	cfg      *config.CircuitBreakerConfig
	logger   *zap.Logger
	circuits map[string]*circuit
	mu       sync.RWMutex
}

type circuit struct {
	state         CircuitState
	failures      int
	successes     int
	lastFailure   time.Time
	halfOpenUntil time.Time
}

// NewCircuitBreaker creates a new circuit breaker
func NewCircuitBreaker(cfg *config.CircuitBreakerConfig, logger *zap.Logger) *CircuitBreaker {
	return &CircuitBreaker{
		cfg:      cfg,
		logger:   logger,
		circuits: make(map[string]*circuit),
	}
}

// Wrap returns middleware that wraps the handler with circuit breaker logic
func (cb *CircuitBreaker) Wrap(serviceName string) gin.HandlerFunc {
	return func(c *gin.Context) {
		if !cb.cfg.Enabled {
			c.Next()
			return
		}

		circuit := cb.getCircuit(serviceName)

		// Check if circuit is open
		if circuit.state == StateOpen {
			if time.Now().After(circuit.halfOpenUntil) {
				// Transition to half-open
				cb.setState(serviceName, StateHalfOpen)
				cb.logger.Info("Circuit breaker transitioning to half-open",
					zap.String("service", serviceName))
			} else {
				cb.logger.Warn("Circuit breaker is open",
					zap.String("service", serviceName))
				abortWithError(c, http.StatusServiceUnavailable,
					"Service temporarily unavailable. Please try again later.")
				return
			}
		}

		// Execute the request
		c.Next()

		// Record the result
		if c.Writer.Status() >= 500 {
			cb.recordFailure(serviceName)
		} else {
			cb.recordSuccess(serviceName)
		}
	}
}

func (cb *CircuitBreaker) getCircuit(serviceName string) *circuit {
	cb.mu.RLock()
	c, exists := cb.circuits[serviceName]
	cb.mu.RUnlock()

	if exists {
		return c
	}

	cb.mu.Lock()
	defer cb.mu.Unlock()

	// Double-check after acquiring write lock
	if c, exists = cb.circuits[serviceName]; exists {
		return c
	}

	c = &circuit{state: StateClosed}
	cb.circuits[serviceName] = c
	return c
}

func (cb *CircuitBreaker) recordFailure(serviceName string) {
	cb.mu.Lock()
	defer cb.mu.Unlock()

	c := cb.circuits[serviceName]
	c.failures++
	c.lastFailure = time.Now()
	c.successes = 0

	if c.failures >= cb.cfg.Threshold {
		c.state = StateOpen
		c.halfOpenUntil = time.Now().Add(cb.cfg.Timeout)
		cb.logger.Warn("Circuit breaker opened",
			zap.String("service", serviceName),
			zap.Int("failures", c.failures))
	}
}

func (cb *CircuitBreaker) recordSuccess(serviceName string) {
	cb.mu.Lock()
	defer cb.mu.Unlock()

	c := cb.circuits[serviceName]

	if c.state == StateHalfOpen {
		c.successes++
		if c.successes >= cb.cfg.HalfOpenRequests {
			c.state = StateClosed
			c.failures = 0
			c.successes = 0
			cb.logger.Info("Circuit breaker closed",
				zap.String("service", serviceName))
		}
	} else {
		// Reset failures count on success in closed state
		if c.failures > 0 {
			c.failures = 0
		}
	}
}

func (cb *CircuitBreaker) setState(serviceName string, state CircuitState) {
	cb.mu.Lock()
	defer cb.mu.Unlock()

	if c, exists := cb.circuits[serviceName]; exists {
		c.state = state
		if state == StateHalfOpen {
			c.successes = 0
		}
	}
}

// GetState returns the current state of a circuit
func (cb *CircuitBreaker) GetState(serviceName string) CircuitState {
	cb.mu.RLock()
	defer cb.mu.RUnlock()

	if c, exists := cb.circuits[serviceName]; exists {
		return c.state
	}
	return StateClosed
}

// Reset resets a circuit to closed state
func (cb *CircuitBreaker) Reset(serviceName string) {
	cb.mu.Lock()
	defer cb.mu.Unlock()

	if c, exists := cb.circuits[serviceName]; exists {
		c.state = StateClosed
		c.failures = 0
		c.successes = 0
		cb.logger.Info("Circuit breaker reset",
			zap.String("service", serviceName))
	}
}
