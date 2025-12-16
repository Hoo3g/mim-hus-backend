package com.mimhus.authentication.domain.service;

import com.mimhus.authentication.domain.model.id.RefreshTokenId;
import com.mimhus.authentication.domain.model.token.RefreshToken;
import com.mimhus.authentication.domain.model.token.TokenStatus;
import com.mimhus.shared_kernel.domain.id.UserId;

import java.time.Instant;
import java.util.Optional;

public interface RefreshTokenService {
    RefreshToken createRefreshToken(UserId userId);
    Optional<RefreshToken> findByToken(String token);
    boolean isValidateToken(String token);
    void revokeToken(RefreshTokenId tokenId);
    void revokeAllUserTokens(UserId userId);
    void cleanupExpiredTokens();

    long countByUserIdAndStatus(UserId userId, TokenStatus status);
    void deleteAllByStatusAndExpiresAtBefore(TokenStatus status, Instant instant);

    UserId extractUserId(String refreshTokenString);
}
