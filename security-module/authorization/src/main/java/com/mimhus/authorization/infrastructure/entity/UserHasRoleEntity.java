package com.mimhus.authorization.infrastructure.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.UUID;

@Entity
@Table(name = "user_has_role", schema = "data")
@IdClass(UserHasRoleEntity.PK.class)
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserHasRoleEntity {

    @Id
    @Column(name = "user_id", columnDefinition = "UUID")
    private UUID userId;

    @Id
    @Column(name = "role_id", columnDefinition = "UUID")
    private UUID roleId;

    public static class PK implements Serializable {
        private UUID userId;
        private UUID roleId;
    }
}
