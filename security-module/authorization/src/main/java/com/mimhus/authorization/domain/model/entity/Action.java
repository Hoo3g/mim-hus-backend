package com.mimhus.authorization.domain.model.entity;

import com.mimhus.authorization.domain.model.id.ActionId;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Action {
    private ActionId id;
    private Instant createdAt;
    private Instant updatedAt;

    private String code;
    private String name;
    private String meta;

    public static Action create (String code, String name, String meta) {
        return new Action(ActionId.generate(),
                Instant.now(),
                Instant.now(),
                code,
                name,
                meta);
    }

    public static Action reconstitute(
            ActionId id,
            Instant createdAt,
            Instant updatedAt,
            String code,
            String name,
            String meta
    ) {
        return new Action(id, createdAt, updatedAt, code, name, meta);
    }

    public void updateActionInfo (String name, String meta) {
        this.name = validateName(name);
        this.meta = meta;
        this.updatedAt = Instant.now();
    }

    private static String validateName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Action name cannot be null or empty");
        }
        return name.trim();
    }
}