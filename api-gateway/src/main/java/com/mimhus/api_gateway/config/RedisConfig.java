package com.mimhus.api_gateway.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mimhus.api_gateway.dto.AuthorizationResponse;
import com.mimhus.api_gateway.dto.TokenValidationResponse;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.ReactiveRedisConnectionFactory;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;

@Configuration
@ConditionalOnProperty(name = "cache.enabled", havingValue = "true")
public class RedisConfig {
    
    @Bean
    public ReactiveRedisTemplate<String, TokenValidationResponse> tokenValidationRedisTemplate(
            ReactiveRedisConnectionFactory connectionFactory,
            ObjectMapper objectMapper) {
        
        StringRedisSerializer keySerializer = new StringRedisSerializer();
        Jackson2JsonRedisSerializer<TokenValidationResponse> valueSerializer = 
            new Jackson2JsonRedisSerializer<>(objectMapper, TokenValidationResponse.class);
        
        RedisSerializationContext<String, TokenValidationResponse> serializationContext = 
            RedisSerializationContext
                .<String, TokenValidationResponse>newSerializationContext()
                .key(keySerializer)
                .value(valueSerializer)
                .hashKey(keySerializer)
                .hashValue(valueSerializer)
                .build();
        
        return new ReactiveRedisTemplate<>(connectionFactory, serializationContext);
    }
    
    @Bean
    public ReactiveRedisTemplate<String, AuthorizationResponse> authorizationRedisTemplate(
            ReactiveRedisConnectionFactory connectionFactory,
            ObjectMapper objectMapper) {
        
        StringRedisSerializer keySerializer = new StringRedisSerializer();
        Jackson2JsonRedisSerializer<AuthorizationResponse> valueSerializer = 
            new Jackson2JsonRedisSerializer<>(objectMapper, AuthorizationResponse.class);
        
        RedisSerializationContext<String, AuthorizationResponse> serializationContext = 
            RedisSerializationContext
                .<String, AuthorizationResponse>newSerializationContext()
                .key(keySerializer)
                .value(valueSerializer)
                .hashKey(keySerializer)
                .hashValue(valueSerializer)
                .build();
        
        return new ReactiveRedisTemplate<>(connectionFactory, serializationContext);
    }
}