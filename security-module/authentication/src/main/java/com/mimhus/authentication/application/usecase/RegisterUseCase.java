package com.mimhus.authentication.application.usecase;

import com.mimhus.authentication.application.dto.AuthResponse;
import com.mimhus.authentication.application.dto.RegisterRequest;
import com.mimhus.authentication.domain.model.UserCredential;
import com.mimhus.authentication.domain.model.token.RefreshToken;
import com.mimhus.authentication.domain.service.JwtService;
import com.mimhus.authentication.domain.service.RefreshTokenService;
import com.mimhus.authentication.domain.service.UserCredentialService;
import com.mimhus.authentication.infrastructure.messaging.KafkaUserEventPublisher;
import com.mimhus.shared_kernel.domain.event.UserRegisteredEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class RegisterUseCase {

    private final UserCredentialService userCredentialService;
    private final RefreshTokenService refreshTokenService;
    private final JwtService jwtService;
    private final KafkaUserEventPublisher eventPublisher;

    @Transactional
    public AuthResponse execute(RegisterRequest request) {
        if (userCredentialService.existsByUsername(request.getUsername())) {
            throw new IllegalArgumentException("Username already exists");
        }

        if (userCredentialService.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email already exists");
        }

        UserCredential user = userCredentialService.createUser(
                request.getUsername(),
                request.getEmail(),
                request.getPassword()
        );

        eventPublisher.publish(
                new UserRegisteredEvent(
                        user.getId().value(),
                        user.getUsername(),
                        user.getEmail(),
                        request.getAccountType().toString(),
                        Instant.now()
                )
        );

        Map<String, Object> claims = Map.of(
                "email", user.getEmail(),
                "enabled", user.isEnabled()
        );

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
                .expiresIn(3600L)
                .accountType(request.getAccountType().toString())
                .build();
    }
}
