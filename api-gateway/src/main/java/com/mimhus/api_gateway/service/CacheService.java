package com.mimhus.api_gateway.service;

import com.mimhus.api_gateway.dto.AuthorizationResponse;
import com.mimhus.api_gateway.dto.TokenValidationResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.Duration;

@Slf4j
@Service
@ConditionalOnProperty(name = "cache.enabled", havingValue = "true")
public class CacheService {
    
    private static final String TOKEN_VALIDATION_PREFIX = "token:validation:";
    private static final String AUTHORIZATION_PREFIX = "authz:";
    
    @Autowired
    private ReactiveRedisTemplate<String, TokenValidationResponse> tokenCacheTemplate;
    
    @Autowired
    private ReactiveRedisTemplate<String, AuthorizationResponse> authzCacheTemplate;
    
    @Value("${cache.ttl:300}")
    private long cacheTtlSeconds;
    
    /**
     * Cache token validation result
     */
    public Mono<Boolean> cacheTokenValidation(String token, TokenValidationResponse response) {
        String key = TOKEN_VALIDATION_PREFIX + token;
        return tokenCacheTemplate.opsForValue()
            .set(key, response, Duration.ofSeconds(cacheTtlSeconds))
            .doOnSuccess(success -> log.debug("Cached token validation for user: {}", response.getUserId()))
            .doOnError(error -> log.error("Failed to cache token validation: {}", error.getMessage()));
    }
    
    /**
     * Get cached token validation result
     */
    public Mono<TokenValidationResponse> getTokenValidation(String token) {
        String key = TOKEN_VALIDATION_PREFIX + token;
        return tokenCacheTemplate.opsForValue()
            .get(key)
            .doOnSuccess(response -> {
                if (response != null) {
                    log.debug("Token validation cache hit for user: {}", response.getUserId());
                }
            });
    }
    
    /**
     * Cache authorization result
     */
    public Mono<Boolean> cacheAuthorization(String cacheKey, AuthorizationResponse response) {
        String key = AUTHORIZATION_PREFIX + cacheKey;
        return authzCacheTemplate.opsForValue()
            .set(key, response, Duration.ofSeconds(cacheTtlSeconds))
            .doOnSuccess(success -> log.debug("Cached authorization for key: {}", cacheKey))
            .doOnError(error -> log.error("Failed to cache authorization: {}", error.getMessage()));
    }
    
    /**
     * Get cached authorization result
     */
    public Mono<AuthorizationResponse> getAuthorization(String cacheKey) {
        String key = AUTHORIZATION_PREFIX + cacheKey;
        return authzCacheTemplate.opsForValue()
            .get(key)
            .doOnSuccess(response -> {
                if (response != null) {
                    log.debug("Authorization cache hit for key: {}", cacheKey);
                }
            });
    }
    
    /**
     * Invalidate token validation cache
     */
    public Mono<Boolean> invalidateTokenValidation(String token) {
        String key = TOKEN_VALIDATION_PREFIX + token;
        return tokenCacheTemplate.delete(key)
            .map(count -> count > 0)
            .doOnSuccess(deleted -> log.debug("Invalidated token validation cache: {}", deleted));
    }
    
    /**
     * Invalidate authorization cache for user
     */
    public Mono<Long> invalidateUserAuthorizations(String userId) {
        String pattern = AUTHORIZATION_PREFIX + userId + ":*";
        return authzCacheTemplate.keys(pattern)
            .flatMap(authzCacheTemplate::delete)
            .reduce(0L, Long::sum)
            .doOnSuccess(count -> log.debug("Invalidated {} authorization cache entries for user: {}", count, userId));
    }
}