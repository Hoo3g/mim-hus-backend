package com.mimhus.authentication.domain.service.impl;

import com.mimhus.authentication.domain.model.id.RefreshTokenId;
import com.mimhus.authentication.domain.model.token.RefreshToken;
import com.mimhus.authentication.domain.model.token.TokenStatus;
import com.mimhus.authentication.domain.repository.RefreshTokenRepository;
import com.mimhus.authentication.domain.service.RefreshTokenService;
import com.mimhus.authentication.domain.service.JwtService;
import com.mimhus.shared_kernel.domain.id.UserId;

import java.time.Instant;
import java.util.Optional;

public class RefreshTokenServiceImpl implements RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtService jwtService;

    public RefreshTokenServiceImpl(RefreshTokenRepository repository,
                                   JwtService jwtService) {
        this.refreshTokenRepository = repository;
        this.jwtService = jwtService;
    }

    @Override
    public RefreshToken createRefreshToken(UserId userId) {

        String tokenValue = jwtService.generateRefreshToken(userId);
        RefreshToken refreshToken = RefreshToken.create(tokenValue, userId);

        return refreshTokenRepository.save(refreshToken);
    }

    @Override
    public Optional<RefreshToken> findByToken(String token) {
        if (token == null || token.isBlank()) {
            return Optional.empty();
        }
        return refreshTokenRepository.findByToken(token);
    }

    @Override
    public boolean isValidateToken(String token) {
        if (token == null || token.isBlank()) {
            return false;
        }

        // Validate JWT signature và expiration
        if (!jwtService.validateToken(token)) {
            return false;
        }

        // Kiểm tra token có trong database không
        Optional<RefreshToken> refreshTokenOpt = refreshTokenRepository.findByToken(token);

        if (refreshTokenOpt.isEmpty()) {
            return false;
        }

        RefreshToken refreshToken = refreshTokenOpt.get();

        // Sử dụng method isActive() của entity (kiểm tra cả expired và revoked)
        if (!refreshToken.isActive()) {
            return false;
        }

        // Verify userId trong JWT khớp với userId trong DB
        UserId tokenUserId = jwtService.extractUserId(token);
        if (!tokenUserId.equals(refreshToken.getUserId())) {
            return false;
        }

        return true;
    }

    @Override
    public void revokeToken(RefreshTokenId tokenId) {
        Optional<RefreshToken> refreshTokenOpt = refreshTokenRepository.findById(tokenId);

        if (refreshTokenOpt.isEmpty()) {
            return;
        }

        RefreshToken refreshToken = refreshTokenOpt.get();

        // Sử dụng method revoke() của entity
        refreshToken.revoke();

        refreshTokenRepository.save(refreshToken);
    }

    @Override
    public void revokeAllUserTokens(UserId userId) {
        // Lấy tất cả active tokens của user
        var tokens = refreshTokenRepository.findAllByUserIdAndStatusActive(userId);

        // Revoke từng token
        tokens.forEach(token -> {
            token.revoke();
            refreshTokenRepository.save(token);
        });
    }

    @Override
    public void cleanupExpiredTokens() {
        Instant now = Instant.now();

        // Xóa tất cả token đã hết hạn
        refreshTokenRepository.deleteAllByExpiresAtBefore(now);
    }

    @Override
    public long countByUserIdAndStatus(UserId userId, TokenStatus status) {
        return refreshTokenRepository.countByUserIdAndStatus(userId, status);
    }

    @Override
    public void deleteAllByStatusAndExpiresAtBefore(TokenStatus status, Instant instant) {
        refreshTokenRepository.deleteAllByStatusAndExpiresAtBefore(status, instant);
    }

    /**
     * Extract userId từ refresh token JWT
     */
    public UserId extractUserId(String token) {
        return jwtService.extractUserId(token);
    }

    public boolean isTokenExpired(String token) {
        return jwtService.isTokenExpired(token);
    }

    public Optional<RefreshToken> getActiveToken(String token) {
        return findByToken(token)
                .filter(RefreshToken::isActive);
    }
}