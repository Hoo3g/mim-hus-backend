package com.mimhus.authorization.domain.model.entity;

import com.mimhus.authorization.domain.model.id.ResourceId;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Resource {
    private ResourceId id;
    private Instant createdAt;
    private Instant updatedAt;

    private String code;
    private String name;
    private String meta;

    public static Resource create (String code, String name, String meta) {
        return new Resource(
                ResourceId.generate(),
                Instant.now(),
                Instant.now(),
                code,
                name,
                meta);
    }

    public static Resource reconstitute(
            ResourceId id,
            Instant createdAt,
            Instant updatedAt,
            String code,
            String name,
            String meta
    ) {
        return new Resource(id, createdAt, updatedAt, code, name, meta);
    }

    public void update(String name, String meta) {
        this.name = validateName(name);
        this.meta = meta;
        this.updatedAt = Instant.now();
    }

    private String validateName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Resource name cannot be null or empty");
        }
        return name.trim();
    }
}