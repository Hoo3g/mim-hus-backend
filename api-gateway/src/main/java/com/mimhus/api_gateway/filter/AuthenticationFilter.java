package com.mimhus.api_gateway.filter;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mimhus.api_gateway.dto.ErrorResponse;
import com.mimhus.api_gateway.dto.TokenValidationResponse;
import com.mimhus.api_gateway.service.CacheService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;

@Slf4j
@Component
public class AuthenticationFilter extends AbstractGatewayFilterFactory<AuthenticationFilter.Config> {

    @Autowired
    private WebClient.Builder webClientBuilder;
    
    @Autowired(required = false)
    private CacheService cacheService;
    
    @Autowired
    private ObjectMapper objectMapper;

    @Value("${services.authentication.url}")
    private String authenticationServiceUrl;

    @Value("${services.authentication.validateEndpoint}")
    private String validateEndpoint;

    public AuthenticationFilter() {
        super(Config.class);
    }

    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> {
            ServerHttpRequest request = exchange.getRequest();
            
            // Extract token from Authorization header
            String token = extractToken(request);
            
            if (token == null || token.isEmpty()) {
                log.warn("Missing or invalid Authorization header for path: {}", request.getPath());
                return onError(exchange, "Missing or invalid Authorization header", HttpStatus.UNAUTHORIZED);
            }
            
            // Check cache first (if enabled)
            if (cacheService != null) {
                return cacheService.getTokenValidation(token)
                    .flatMap(cachedResponse -> {
                        log.debug("Token validation found in cache for user: {}", cachedResponse.getUserId());
                        return processValidToken(exchange, chain, cachedResponse);
                    })
                    .switchIfEmpty(validateTokenWithService(exchange, chain, token));
            }
            
            // Validate token with Authentication Service
            return validateTokenWithService(exchange, chain, token);
        };
    }
    
    private Mono<Void> validateTokenWithService(ServerWebExchange exchange, 
                                                  GatewayFilterChain chain,
                                                  String token) {
        log.debug("Validating token with Authentication Service");
        
        return webClientBuilder.build()
            .post()
            .uri(authenticationServiceUrl + validateEndpoint)
            .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
            .retrieve()
            .onStatus(status -> status.is4xxClientError() || status.is5xxServerError(),
                response -> {
                    log.error("Authentication service returned error: {}", response.statusCode());
                    return Mono.error(new RuntimeException("Token validation failed"));
                })
            .bodyToMono(TokenValidationResponse.class)
            .flatMap(validationResponse -> {
                if (!validationResponse.isValid()) {
                    log.warn("Invalid token for user: {}", validationResponse.getUserId());
                    return onError(exchange, "Invalid or expired token", HttpStatus.UNAUTHORIZED);
                }
                
                log.info("Token validated successfully for user: {}", validationResponse.getUserId());
                
                // Cache the validation result
                if (cacheService != null) {
                    cacheService.cacheTokenValidation(token, validationResponse).subscribe();
                }
                
                return processValidToken(exchange, chain, validationResponse);
            })
            .onErrorResume(error -> {
                log.error("Error during token validation: {}", error.getMessage());
                return onError(exchange, "Authentication service unavailable", HttpStatus.SERVICE_UNAVAILABLE);
            });
    }
    
    private Mono<Void> processValidToken(ServerWebExchange exchange,
                                          org.springframework.cloud.gateway.filter.GatewayFilterChain chain,
                                          TokenValidationResponse validationResponse) {
        // Add user information to request headers for downstream services
        ServerHttpRequest modifiedRequest = exchange.getRequest()
            .mutate()
            .header("X-User-Id", validationResponse.getUserId())
            .header("X-Username", validationResponse.getUsername())
            .header("X-User-Email", validationResponse.getEmail())
            .header("X-User-Roles", String.join(",", validationResponse.getRoles()))
            .build();
        
        ServerWebExchange modifiedExchange = exchange.mutate()
            .request(modifiedRequest)
            .build();
        
        // Store validation response in exchange attributes for Authorization filter
        modifiedExchange.getAttributes().put("tokenValidation", validationResponse);
        
        return chain.filter(modifiedExchange);
    }
    
    private String extractToken(ServerHttpRequest request) {
        String bearerToken = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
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