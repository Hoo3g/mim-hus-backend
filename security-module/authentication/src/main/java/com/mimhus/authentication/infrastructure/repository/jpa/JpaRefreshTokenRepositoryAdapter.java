package com.mimhus.authentication.infrastructure.repository.jpa;

import com.mimhus.authentication.domain.model.token.TokenStatus;
import com.mimhus.authentication.infrastructure.entity.RefreshTokenEntity;
import com.mimhus.shared_kernel.domain.id.UserId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface JpaRefreshTokenRepositoryAdapter extends JpaRepository<RefreshTokenEntity, UUID> {

    // 🔹 Tìm theo chuỗi token
    @Query("""
        SELECT r
        FROM RefreshTokenEntity r
        WHERE r.refreshToken = :token
    """)
    Optional<RefreshTokenEntity> findByRefreshToken(@Param("token") String token);

    // 🔹 Lấy tất cả token của user
    @Query("""
        SELECT r
        FROM RefreshTokenEntity r
        WHERE r.userId = :userId
    """)
    List<RefreshTokenEntity> findAllByUserId(@Param("userId") UUID userId);

    // 🔹 Xóa tất cả token của user
    @Modifying
    @Query("""
        DELETE FROM RefreshTokenEntity r
        WHERE r.userId = :userId
    """)
    void deleteAllByUserId(@Param("userId") UUID userId);

    // 🔹 Lấy tất cả token đang ACTIVE của user
    @Query("""
        SELECT r
        FROM RefreshTokenEntity r
        WHERE r.userId = :userId AND r.status = com.mimhus.authentication.domain.model.token.TokenStatus.ACTIVE
    """)
    List<RefreshTokenEntity> findAllByUserIdAndStatusActive(@Param("userId") UUID userId);

    // 🔹 Đếm token theo user và trạng thái
    @Query("""
        SELECT COUNT(r)
        FROM RefreshTokenEntity r
        WHERE r.userId = :userId AND r.status = :status
    """)
    long countByUserIdAndStatus(@Param("userId") UUID userId, @Param("status") TokenStatus status);

    // 🔹 Xóa tất cả token theo status và hạn
    @Modifying
    @Query("""
        DELETE FROM RefreshTokenEntity r
        WHERE r.status = :status AND r.expiresAt < :instant
    """)
    void deleteAllByStatusAndExpiresAtBefore(@Param("status") TokenStatus status, @Param("instant") Instant instant);

    // 🔹 Tìm token cũ nhất theo user và status (phục vụ giới hạn số refresh token)
    @Query("""
        SELECT r
        FROM RefreshTokenEntity r
        WHERE r.userId = :userId AND r.status = :status
        ORDER BY r.issuedAt ASC
    """)
    Optional<RefreshTokenEntity> findOldestByUserIdAndStatus(@Param("userId") UUID userId, @Param("status") TokenStatus status);

    @Query("""
            DELETE FROM RefreshTokenEntity r
            WHERE r.userId = :userId
            """)
    void deleteByUserId(@Param("userId") UserId userId);

    @Query("""
            SELECT r
            FROM RefreshTokenEntity r
            WHERE r.userId =: userId
            """)
    List<RefreshTokenEntity> findRefreshTokensByUserId(@Param("userId") UserId userId);
}
