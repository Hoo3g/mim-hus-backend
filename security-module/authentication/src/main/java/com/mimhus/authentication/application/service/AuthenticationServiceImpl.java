package com.mimhus.authentication.application.service;

import com.mimhus.authentication.application.dto.*;
import com.mimhus.authentication.domain.model.UserCredential;
import com.mimhus.authentication.domain.model.token.RefreshToken;
import com.mimhus.authentication.domain.repository.UserCredentialRepository;
import com.mimhus.authentication.domain.service.JwtService;
import com.mimhus.authentication.domain.service.PasswordService;
import com.mimhus.authentication.domain.service.RefreshTokenService;
import com.mimhus.authentication.infrastructure.messaging.KafkaUserEventPublisher;
import com.mimhus.shared_kernel.domain.event.UserRegisteredEvent;
import com.mimhus.shared_kernel.domain.id.UserId;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@Service
@Transactional
public class AuthenticationServiceImpl {

    private final UserCredentialRepository userCredentialRepository;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;
    private final AuthenticationManager authenticationManager;
    private final PasswordService passwordService;
    private final KafkaUserEventPublisher eventPublisher;
    private final long accessTokenExpirationMs;

    public AuthenticationServiceImpl(
            UserCredentialRepository userCredentialRepository,
            JwtService jwtService,
            RefreshTokenService refreshTokenService,
            AuthenticationManager authenticationManager,
            PasswordService passwordService,
            KafkaUserEventPublisher eventPublisher,
            @Value("${jwt.access-token-expiration}")long accessTokenExpirationMs
    ) {
        this.userCredentialRepository = userCredentialRepository;
        this.jwtService = jwtService;
        this.refreshTokenService = refreshTokenService;
        this.authenticationManager = authenticationManager;
        this.passwordService = passwordService;
        this.eventPublisher = eventPublisher;
        this.accessTokenExpirationMs = accessTokenExpirationMs;
    }

    public AuthResponse register(RegisterRequest request) {
        userCredentialRepository.findByUsername(request.getUsername())
                .ifPresent(u -> { throw new IllegalArgumentException("Username already exists"); });

        userCredentialRepository.findByEmail(request.getEmail())
                .ifPresent(u -> { throw new IllegalArgumentException("Email already exists"); });

        String hashPassword = passwordService.hashPassword(request.getPassword());

        UserCredential user = UserCredential.builder()
                .id(UserId.generate())
                .username(request.getUsername())
                .email(request.getEmail())
                .passwordHash(hashPassword)
                .enabled(true)
                .createdAt(Instant.now())
                .build();

        user = userCredentialRepository.save(user);

        eventPublisher.publish(
                new UserRegisteredEvent(
                        user.getId().value(),
                        request.getFullName(),
                        user.getEmail(),
                        request.getAccountType().toString(),
                        Instant.now()
                )
        );

        return generateAuthResponse(user);
    }

    public AuthResponse login(LoginRequest request) {
        var user = userCredentialRepository.findByUsername(request.getUsernameOrEmail())
                .orElseThrow(() -> new IllegalArgumentException("Invalid username or password"));

        if (!passwordService.matches(request.getPassword(), user.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid username or password");
        }

        if (!user.isEnabled()) {
            throw new IllegalStateException("Account is disabled");
        }

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsernameOrEmail(),
                        request.getPassword()
                )
        );

        return generateAuthResponse(user);
    }

    public AuthResponse refreshToken(RefreshTokenRequest request) {
        String refreshTokenString = request.getRefreshToken();

        if (!refreshTokenService.isValidateToken(refreshTokenString)) {
            throw new IllegalArgumentException("Invalid or expired refresh token");
        }

        UserId userId = refreshTokenService.extractUserId(refreshTokenString);

        UserCredential user = userCredentialRepository.findById(userId)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        Map<String, Object> claims = buildClaims(user);
        String accessToken = jwtService.generateAccessToken(user.getId(), user.getUsername(), claims);

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshTokenString)
                .tokenType("Bearer")
                .expiresIn(accessTokenExpirationMs / 1000)
                .build();
    }

    public void logout(String refreshTokenString) {
        if (refreshTokenString == null || refreshTokenString.isBlank()) return;
        refreshTokenService.findByToken(refreshTokenString)
                .ifPresent(token -> refreshTokenService.revokeToken(token.getId()));
    }

    public void logoutAllDevices(UserId userId) {
        refreshTokenService.revokeAllUserTokens(userId);
    }

    private AuthResponse generateAuthResponse(UserCredential user) {
        Map<String, Object> claims = buildClaims(user);

        String accessToken = jwtService.generateAccessToken(
                user.getId(),
                user.getUsername(),
                claims
        );

        RefreshToken refreshToken = refreshTokenService.createRefreshToken(user.getId());

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken.getRefreshToken())
                .tokenType("Bearer")
                .expiresIn(accessTokenExpirationMs / 1000)
                .build();
    }

    private Map<String, Object> buildClaims(UserCredential user) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("email", user.getEmail());
        return claims;
    }
}
