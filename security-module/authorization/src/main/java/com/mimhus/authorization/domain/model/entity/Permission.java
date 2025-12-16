package com.mimhus.authorization.domain.model.entity;

import com.mimhus.authorization.domain.model.id.ActionId;
import com.mimhus.authorization.domain.model.id.PermissionId;
import com.mimhus.authorization.domain.model.id.ResourceId;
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
public class Permission {
    private PermissionId id;
    private Instant createdAt;
    private Instant updatedAt;

    private RoleId roleId;
    private ResourceId resourceId;
    private ActionId actionId;

    public static Permission create (
            PermissionId permissionId,
            RoleId roleId,
            ResourceId resourceId,
            ActionId actionId,
            Instant now
    ) {
        return new Permission(
                permissionId,
                now,
                now,
                roleId,
                resourceId,
                actionId
        );
    }

    public static Permission reconstitute(
            PermissionId id,
            Instant createdAt,
            Instant updatedAt,
            RoleId roleId,
            ResourceId resourceId,
            ActionId actionId
    ) {
        return new Permission(id, createdAt, updatedAt, roleId, resourceId, actionId);
    }

    public void update(RoleId roleId, ActionId actionId, ResourceId resourceId) {
        validateId(roleId, "roleId");
        validateId(actionId, "actionId");
        validateId(resourceId, "resourceId");

        this.roleId = roleId;
        this.actionId = actionId;
        this.resourceId = resourceId;

        this.updatedAt = Instant.now();
    }

    public boolean matches(ResourceId resourceId, ActionId actionId) {
        return this.resourceId.equals(resourceId)
                && this.actionId.equals(actionId);
    }

    private void validateId(Object id, String idName) {
        if (id == null) {
            throw new IllegalArgumentException(idName + " cannot be null");
        }
    }
}
