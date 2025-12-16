package com.mimhus.authentication.domain.model.token;

import com.mimhus.authentication.domain.model.id.RefreshTokenId;
import com.mimhus.shared_kernel.domain.id.UserId;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class RefreshToken {
    private RefreshTokenId id;
    private UserId userId;
    private String refreshToken;
    private Instant issuedAt;
    private Instant expiresAt;
    private TokenStatus status;

    private static final long DEFAULT_TTL_SECONDS = 60L * 60 * 24 * 7;

    private RefreshToken(UserId userId, String token, Instant issuedAt, Instant expiresAt) {
        this.id = RefreshTokenId.of(UUID.randomUUID().toString());
        this.userId = userId;
        this.refreshToken = token;
        this.issuedAt = issuedAt;
        this.expiresAt = expiresAt;
        this.status = TokenStatus.ACTIVE;
    }

    public static RefreshToken create (String tokenValue, UserId userId) {
        Instant now = Instant.now();
        Instant expires = now.plusSeconds(DEFAULT_TTL_SECONDS);
        return new RefreshToken(
                new RefreshTokenId(UUID.randomUUID().toString()),
                userId,
                tokenValue,
                now,
                expires,
                TokenStatus.ACTIVE
        );
    }

    public boolean isExpired() {
        return Instant.now().isAfter(expiresAt);
    }

    public boolean isRevoke() {
        return this.status == TokenStatus.REVOKED;
    }

    public void revoke () {
        this.status = TokenStatus.REVOKED;
    }

    public boolean isActive() {
        return !isExpired() && this.status == TokenStatus.ACTIVE;
    }
}
