package com.mimhus.authorization.infrastructure.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "permissions", schema = "data",
       uniqueConstraints = @UniqueConstraint(columnNames = {"role_id", "resource_id", "action_id"}))
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PermissionEntity {

    @Id
    @Column(columnDefinition = "UUID")
    private UUID id;

    @Column(name = "role_id", columnDefinition = "UUID", nullable = false)
    private UUID roleId;

    @Column(name = "resource_id", columnDefinition = "UUID", nullable = false)
    private UUID resourceId;

    @Column(name = "action_id", columnDefinition = "UUID", nullable = false)
    private UUID actionId;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();
}
