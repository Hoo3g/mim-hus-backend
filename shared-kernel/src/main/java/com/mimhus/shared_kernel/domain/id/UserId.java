package com.mimhus.shared_kernel.domain.id;

import java.util.UUID;

public record UserId(String value) implements ValueId {

    public UserId {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("UserId cannot be null or empty");
        }
    }

    public static UserId of (String value) {
        return new UserId(value);
    }

    public static UserId generate () {
        return new UserId(UUID.randomUUID().toString());
    }
}
