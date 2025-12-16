package com.mimhus.api_gateway.filter;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mimhus.api_gateway.dto.AuthorizationRequest;
import com.mimhus.api_gateway.dto.AuthorizationResponse;
import com.mimhus.api_gateway.dto.ErrorResponse;
import com.mimhus.api_gateway.dto.TokenValidationResponse;
import com.mimhus.api_gateway.service.CacheService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;

@Slf4j
@Component
public class AuthorizationFilter extends AbstractGatewayFilterFactory<AuthorizationFilter.Config> {

    @Autowired
    private WebClient.Builder webClientBuilder;
    
    @Autowired(required = false)
    private CacheService cacheService;
    
    @Autowired
    private ObjectMapper objectMapper;

    @Value("${services.authorization.url}")
    private String authorizationServiceUrl;

    @Value("${services.authorization.checkEndpoint}")
    private String checkEndpoint;

    public AuthorizationFilter() {
        super(Config.class);
    }

    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> {
            // Get token validation from exchange attributes (set by AuthenticationFilter)
            TokenValidationResponse tokenValidation = exchange.getAttribute("tokenValidation");
            
            if (tokenValidation == null) {
                log.error("Token validation not found in exchange attributes");
                return onError(exchange, "Authentication required", HttpStatus.UNAUTHORIZED);
            }
            
            String resource = exchange.getRequest().getPath().value();
            String method = exchange.getRequest().getMethod().name();
            
            // Create authorization cache key
            String cacheKey = String.format("%s:%s:%s", 
                tokenValidation.getUserId(), resource, method);
            
            // Check cache first (if enabled)
            if (cacheService != null) {
                return cacheService.getAuthorization(cacheKey)
                    .flatMap(cachedResponse -> {
                        log.debug("Authorization found in cache for user: {} on resource: {}", 
                            tokenValidation.getUserId(), resource);
                        if (cachedResponse.isAuthorized()) {
                            return chain.filter(exchange);
                        } else {
                            return onError(exchange, 
                                "Access denied: " + cachedResponse.getReason(), 
                                HttpStatus.FORBIDDEN);
                        }
                    })
                    .switchIfEmpty(checkAuthorizationWithService(exchange, chain, 
                        tokenValidation, resource, method, cacheKey));
            }
            
            // Check authorization with Authorization Service
            return checkAuthorizationWithService(exchange, chain, 
                tokenValidation, resource, method, cacheKey);
        };
    }
    
    private Mono<Void> checkAuthorizationWithService(
            ServerWebExchange exchange,
            org.springframework.cloud.gateway.filter.GatewayFilterChain chain,
            TokenValidationResponse tokenValidation,
            String resource,
            String method,
            String cacheKey) {
        
        log.debug("Checking authorization for user: {} on resource: {} with method: {}", 
            tokenValidation.getUserId(), resource, method);
        
        AuthorizationRequest authRequest = new AuthorizationRequest(
            tokenValidation.getUserId(),
            tokenValidation.getRoles(),
            resource,
            method
        );
        
        return webClientBuilder.build()
            .post()
            .uri(authorizationServiceUrl + checkEndpoint)
            .bodyValue(authRequest)
            .retrieve()
            .onStatus(status -> status.is4xxClientError() || status.is5xxServerError(),
                response -> {
                    log.error("Authorization service returned error: {}", response.statusCode());
                    return Mono.error(new RuntimeException("Authorization check failed"));
                })
            .bodyToMono(AuthorizationResponse.class)
            .flatMap(authResponse -> {
                // Cache the authorization result
                if (cacheService != null) {
                    cacheService.cacheAuthorization(cacheKey, authResponse).subscribe();
                }
                
                if (authResponse.isAuthorized()) {
                    log.info("Access granted for user: {} on resource: {}", 
                        tokenValidation.getUserId(), resource);
                    return chain.filter(exchange);
                } else {
                    log.warn("Access denied for user: {} on resource: {}. Reason: {}", 
                        tokenValidation.getUserId(), resource, authResponse.getReason());
                    return onError(exchange, 
                        "Access denied: " + authResponse.getReason(), 
                        HttpStatus.FORBIDDEN);
                }
            })
            .onErrorResume(error -> {
                log.error("Error during authorization check: {}", error.getMessage());
                return onError(exchange, 
                    "Authorization service unavailable", 
                    HttpStatus.SERVICE_UNAVAILABLE);
            });
    }
    
    private Mono<Void> onError(ServerWebExchange exchange, String message, HttpStatus status) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(status);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        
        ErrorResponse errorResponse = new ErrorResponse(
            status.value(),
            message,
            exchange.getRequest().getPath().value()
        );
        
        try {
            byte[] bytes = objectMapper.writeValueAsBytes(errorResponse);
            DataBuffer buffer = response.bufferFactory().wrap(bytes);
            return response.writeWith(Mono.just(buffer));
        } catch (JsonProcessingException e) {
            log.error("Error writing error response", e);
            byte[] bytes = message.getBytes(StandardCharsets.UTF_8);
            DataBuffer buffer = response.bufferFactory().wrap(bytes);
            return response.writeWith(Mono.just(buffer));
        }
    }

    public static class Config {
        // Configuration properties if needed
    }
}