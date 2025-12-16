package com.mimhus.authorization.domain.model.id;

import com.mimhus.shared_kernel.domain.id.ValueId;

import java.util.Objects;
import java.util.UUID;

public record ResourceId (String value) implements ValueId {

    public ResourceId {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("ResourceId cannot be null or empty");
        }
    }

    public static ResourceId of (String value) {
        return new ResourceId(value);
    }

    public static ResourceId generate () {
        return new ResourceId(UUID.randomUUID().toString());
    }

    public boolean equals (Object o) {
        if (this == o) return true;
        if (o == null || this.getClass() != o.getClass()) return false;
        ResourceId resourceId = (ResourceId) o;
        return Objects.equals(value, resourceId.value);
    }
}
