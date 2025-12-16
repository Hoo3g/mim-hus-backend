package com.mimhus.authentication.domain.repository;

import com.mimhus.authentication.domain.model.id.RefreshTokenId;
import com.mimhus.authentication.domain.model.token.RefreshToken;
import com.mimhus.authentication.domain.model.token.TokenStatus;
import com.mimhus.shared_kernel.domain.id.UserId;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface RefreshTokenRepository {
    Optional<RefreshToken> findById(RefreshTokenId id);

    // Tìm theo refreshToken (không phải token)
    Optional<RefreshToken> findByToken(String refreshToken);

    // Tìm theo userId và status = ACTIVE
    List<RefreshToken> findAllByUserIdAndStatusActive(UserId userId);

    // Tìm tất cả tokens của user (bao gồm cả revoked)
    List<RefreshToken> findByUserId(UserId userId);

    RefreshToken save(RefreshToken refreshToken);

    void deleteRefreshTokenByTokenId(RefreshTokenId id);
    void deleteByUserId(UserId userId);

    // Xóa tokens hết hạn
    void deleteAllByExpiresAtBefore(Instant instant);

    // Lấy token cũ nhất của user (theo issuedAt)
    Optional<RefreshToken> findOldestByUserIdAndStatus(UserId userId, TokenStatus status);

    long countByUserIdAndStatus(UserId userId, TokenStatus status);

    void deleteAllByStatusAndExpiresAtBefore(TokenStatus status, Instant instant);
}