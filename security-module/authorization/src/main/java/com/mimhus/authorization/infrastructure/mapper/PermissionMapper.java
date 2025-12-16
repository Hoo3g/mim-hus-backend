package com.mimhus.authorization.infrastructure.mapper;

import com.mimhus.authorization.domain.model.entity.Permission;
import com.mimhus.authorization.domain.model.id.ActionId;
import com.mimhus.authorization.domain.model.id.PermissionId;
import com.mimhus.authorization.domain.model.id.ResourceId;
import com.mimhus.authorization.domain.model.id.RoleId;
import com.mimhus.authorization.infrastructure.entity.PermissionEntity;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class PermissionMapper {

    public Permission toDomain(PermissionEntity permissionEntity) {
        if (permissionEntity == null) {
            return null;
        }

        return Permission.builder()
                .id(PermissionId.of(permissionEntity.getId().toString()))
                .roleId(RoleId.of(permissionEntity.getRoleId().toString()))
                .resourceId(ResourceId.of(permissionEntity.getResourceId().toString()))
                .actionId(ActionId.of(permissionEntity.getActionId().toString()))
                .updatedAt(permissionEntity.getUpdatedAt())
                .createdAt(permissionEntity.getCreatedAt())
                .build();
    }

    public PermissionEntity toEntity (Permission permission) {
        if (permission == null) {
            return null;
        }

        return PermissionEntity.builder()
                .id(UUID.fromString(permission.getId().value()))
                .roleId(UUID.fromString(permission.getRoleId().value()))
                .actionId(UUID.fromString(permission.getActionId().value()))
                .resourceId(UUID.fromString(permission.getResourceId().value()))
                .createdAt(permission.getCreatedAt())
                .updatedAt(permission.getUpdatedAt())
                .build();

    }

    public List<Permission> toDomainList(List<PermissionEntity> entities) {
        if (entities.isEmpty()) {
            return null;
        }

        return entities.stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    public List<PermissionEntity> toEntityList(List<Permission> domains) {
        if (domains.isEmpty()) {
            return null;
        }

        return domains.stream()
                .map(this::toEntity)
                .collect(Collectors.toList());
    }
}
