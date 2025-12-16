package com.mimhus.authorization.domain.model.id;

import com.mimhus.shared_kernel.domain.id.ValueId;

import java.util.UUID;

public record ActionId (String value) implements ValueId {

    public ActionId {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("ActionId cannot be null or empty");
        }
    }

    public static ActionId generate() {
        return new ActionId(UUID.randomUUID().toString());
    }

    public static ActionId of (String value) {
        return new ActionId(value);
    }


}
