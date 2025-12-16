package com.mimhus.authorization.application.usecase.authorization;

import com.mimhus.authorization.domain.model.id.ActionId;
import com.mimhus.authorization.domain.model.id.ResourceId;
import com.mimhus.authorization.domain.model.id.RoleId;
import com.mimhus.authorization.domain.service.PermissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RevokePermissionUseCase {
    private final PermissionService permissionService;

    public void execute(RoleId roleId, ResourceId resourceId, ActionId actionId) {
        if (!permissionService.hasPermission(roleId, resourceId, actionId)) {
            throw new IllegalArgumentException("Permission not found");
        }
        permissionService.revokePermission(roleId, resourceId, actionId);
    }
}