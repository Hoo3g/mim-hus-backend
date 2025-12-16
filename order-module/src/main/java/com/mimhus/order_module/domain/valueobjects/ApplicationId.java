package com.mimhus.order_module.domain.valueobjects;

import lombok.Getter;

import java.util.Objects;
import java.util.UUID;

@Getter
public class ApplicationId {
    private final UUID value;

    private ApplicationId (UUID value) {
        this.value = Objects.requireNonNull(value, "ApplicationId cannot be null");
    }

    public static ApplicationId of(UUID value) {
        return new ApplicationId(value);
    }

    public static ApplicationId generate() {
        return new ApplicationId(UUID.randomUUID());
    }

    @Override
    public String toString() {
        return value.toString();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ApplicationId that)) return false;
        return Objects.equals(value, that.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }
}
