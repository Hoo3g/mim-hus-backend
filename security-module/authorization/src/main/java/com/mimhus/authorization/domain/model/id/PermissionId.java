package com.mimhus.authorization.domain.model.id;

import com.mimhus.shared_kernel.domain.id.ValueId;

import java.util.Objects;
import java.util.UUID;

public record PermissionId (String value) implements ValueId {

    public PermissionId {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("PermissionId cannot be null or empty");
        }
    }

    public static PermissionId of (String value) {
        return new PermissionId(value);
    }

    public static PermissionId generate () {
        return new PermissionId(UUID.randomUUID().toString());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PermissionId roleId = (PermissionId) o;
        return Objects.equals(value, roleId.value);
    }
}
