package com.mimhus.order_module.domain.valueobjects;

import lombok.Getter;

import java.util.Objects;
import java.util.UUID;


@Getter
public class PostId {

    private final UUID value;

    private PostId (UUID value) {
        this.value = Objects.requireNonNull(value, "PostId cannot be null");
    }

    public static PostId of(UUID value) {
        return new PostId(value);
    }

    public static PostId generate() {
        return new PostId(UUID.randomUUID());
    }

    @Override
    public String toString() {
        return value.toString();
    }

}
