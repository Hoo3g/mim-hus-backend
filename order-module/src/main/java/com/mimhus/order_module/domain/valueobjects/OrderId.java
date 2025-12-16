package com.mimhus.order_module.domain.valueobjects;

import java.util.Objects;
import java.util.UUID;

public class OrderId {
    private final UUID value;

    private OrderId (UUID value) {
        this.value = Objects.requireNonNull(value, "OrderId cannot be null");
    }

    public static OrderId of(UUID value) {
        return new OrderId(value);
    }

    public static OrderId generate() {
        return new OrderId(UUID.randomUUID());
    }

    @Override
    public String toString() {
        return value.toString();
    }
}
