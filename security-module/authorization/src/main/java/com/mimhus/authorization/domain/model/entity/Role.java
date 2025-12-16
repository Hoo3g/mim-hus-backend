package com.mimhus.authorization.domain.model.entity;

import com.mimhus.authorization.domain.model.id.RoleId;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Role {
    private RoleId id;
    private Instant createdAt;
    private Instant updatedAt;

    private String code;
    private String name;
    private String meta;

    public static Role create(String code, String name, String meta) {
        return new Role(
                RoleId.generate(),
                Instant.now(),
                Instant.now(),
                code,
                name,
                meta
        );
    }

    // Reconstitute from persistence
    public static Role reconstitute(
            RoleId id,
            Instant createdAt,
            Instant updatedAt,
            String code,
            String name,
            String meta
    ) {
        return new Role(id, createdAt, updatedAt, code, name, meta);
    }

    public void changeCode(String newCode) {
        validateCode(newCode);
        this.code = newCode;
        this.updatedAt = Instant.now();
    }

    public void changeName(String newName) {
        validateName(name);
        this.name = newName;
        this.updatedAt = Instant.now();
    }

    public void updateMeta(String newMeta) {
        this.meta = newMeta;
        this.updatedAt = Instant.now();
    }

    private void validateCode(String code) {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("Role code cannot be null or empty");
        }
    }

    private void validateName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Role name cannot be null or empty");
        }
    }


}
