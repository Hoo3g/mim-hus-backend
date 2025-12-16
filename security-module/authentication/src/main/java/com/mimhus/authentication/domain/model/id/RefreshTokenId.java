package com.mimhus.authentication.domain.model.id;

import com.mimhus.shared_kernel.domain.id.ValueId;
import java.util.UUID;

public record RefreshTokenId (String value) implements ValueId {

    public RefreshTokenId {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Refresh Token ID cannot be null or empty");
        }
    }

    public static RefreshTokenId generate () {
        return new RefreshTokenId(UUID.randomUUID().toString());
    }

    public static RefreshTokenId of (String value) {
        return new RefreshTokenId(value);
    }
}
