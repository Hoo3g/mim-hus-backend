package com.mimhus.authentication.application.usecase;

import com.mimhus.authentication.application.dto.AuthResponse;
import com.mimhus.authentication.application.dto.LoginRequest;
import com.mimhus.authentication.domain.model.UserCredential;
import com.mimhus.authentication.domain.model.token.RefreshToken;
import com.mimhus.authentication.domain.service.JwtService;
import com.mimhus.authentication.domain.service.RefreshTokenService;
import com.mimhus.authentication.domain.service.UserCredentialService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class LoginUseCase {
    private final UserCredentialService userCredentialService;
    private final RefreshTokenService refreshTokenService;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Transactional
    public AuthResponse execute(LoginRequest request) {
        // Find user by username or email
        UserCredential user = userCredentialService
                .findByUsername(request.getUsernameOrEmail())
                .or(() -> userCredentialService.findByEmail(request.getUsernameOrEmail()))
                .orElseThrow(() -> new IllegalArgumentException("Invalid credentials"));

        // Check if user is locked
        if (user.isAccountLocked()) {
            throw new IllegalStateException("Account is locked");
        }

        // Check if user is enabled
        if (!user.isEnabled()) {
            throw new IllegalStateException("Account is not enabled");
        }

        // Verify password
        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid credentials");
        }

        // Generate tokens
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
                .expiresIn(3600L) // 1 hour in seconds
                .build();
    }
}