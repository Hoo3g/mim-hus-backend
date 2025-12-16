package com.mimhus.authentication.application.usecase;

import com.mimhus.authentication.application.dto.AuthResponse;
import com.mimhus.authentication.application.dto.RefreshTokenRequest;
import com.mimhus.authentication.domain.model.UserCredential;
import com.mimhus.authentication.domain.model.token.RefreshToken;
import com.mimhus.authentication.domain.service.JwtService;
import com.mimhus.authentication.domain.service.RefreshTokenService;
import com.mimhus.authentication.domain.service.UserCredentialService;
import com.mimhus.shared_kernel.domain.id.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class RefreshTokenUseCase {
    private final RefreshTokenService refreshTokenService;
    private final UserCredentialService userCredentialService;
    private final JwtService jwtService;

    @Transactional
    public AuthResponse execute(RefreshTokenRequest request) {
        // Validate refresh token
        if (!refreshTokenService.isValidateToken(request.getRefreshToken())) {
            throw new IllegalArgumentException("Invalid or expired refresh token");
        }

        // Extract user ID
        UserId userId = refreshTokenService.extractUserId(request.getRefreshToken());

        // Get user details
        UserCredential user = userCredentialService
                .findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        // Revoke old refresh token
        RefreshToken oldToken = refreshTokenService
                .findByToken(request.getRefreshToken())
                .orElseThrow(() -> new IllegalArgumentException("Token not found"));

        refreshTokenService.revokeToken(oldToken.getId());

        // Generate new tokens
        Map<String, Object> claims = Map.of(
                "email", user.getEmail(),
                "enabled", user.isEnabled()
        );
        String accessToken = jwtService.generateAccessToken(
                userId,
                user.getUsername(),
                claims
        );
        RefreshToken newRefreshToken = refreshTokenService.createRefreshToken(userId);

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(newRefreshToken.getRefreshToken())
                .tokenType("Bearer")
                .expiresIn(3600L) // 1 hour in seconds
                .build();
    }
}
