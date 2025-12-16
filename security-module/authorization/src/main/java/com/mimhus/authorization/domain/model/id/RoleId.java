package com.mimhus.authorization.domain.model.id;

import com.mimhus.shared_kernel.domain.id.ValueId;

import java.util.Objects;
import java.util.UUID;

public record RoleId(String value) implements ValueId {
    public RoleId {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("RoleId cannot be null or empty");
        }
    }

    public static RoleId of(String value) {
        return new RoleId(value);
    }

    public static RoleId generate() {
        return new RoleId(UUID.randomUUID().toString());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        RoleId roleId = (RoleId) o;
        return Objects.equals(value, roleId.value);
    }

}
