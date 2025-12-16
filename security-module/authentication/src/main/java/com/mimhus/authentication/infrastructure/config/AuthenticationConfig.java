package com.mimhus.authentication.infrastructure.config;

import com.mimhus.authentication.domain.repository.RefreshTokenRepository;
import com.mimhus.authentication.domain.repository.UserCredentialRepository;
import com.mimhus.authentication.domain.service.JwtService;
import com.mimhus.authentication.domain.service.PasswordService;
import com.mimhus.authentication.domain.service.RefreshTokenService;
import com.mimhus.authentication.domain.service.UserCredentialService;
import com.mimhus.authentication.domain.service.impl.RefreshTokenServiceImpl;
import com.mimhus.authentication.domain.service.impl.UserCredentialServiceImpl;
import com.mimhus.authentication.infrastructure.mapper.RefreshTokenMapper;
import com.mimhus.authentication.infrastructure.mapper.UserCredentialMapper;
import com.mimhus.authentication.infrastructure.security.JwtServiceImpl;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


@Configuration
public class AuthenticationConfig {

    @Bean
    public JwtService jwtService(@Value("${jwt.private-key-path}") String base64PrivateKey,
                                 @Value("${jwt.public-key-path}") String base64PublicKey,
                                 @Value("${jwt.access-token-expiration}") long accessTokenExpirationMs,
                                 @Value("${jwt.refresh-token-expiration}") long refreshTokenExpirationMs) {
        return new JwtServiceImpl(base64PrivateKey, base64PublicKey, accessTokenExpirationMs, refreshTokenExpirationMs);
    }

    @Bean
    public RefreshTokenService refreshTokenService(RefreshTokenRepository repository, JwtService jwtService) {
        return new RefreshTokenServiceImpl(repository, jwtService);
    }

    @Bean
    public UserCredentialMapper userCredentialMapper() {
        return new UserCredentialMapper();
    }

    @Bean
    public UserCredentialService userCredentialService(UserCredentialRepository userRepository,
                                                       PasswordService passwordService) {
        return new UserCredentialServiceImpl(userRepository, passwordService);
    }

    @Bean
    public RefreshTokenMapper refreshTokenMapper() {
        return new RefreshTokenMapper();
    }
}
