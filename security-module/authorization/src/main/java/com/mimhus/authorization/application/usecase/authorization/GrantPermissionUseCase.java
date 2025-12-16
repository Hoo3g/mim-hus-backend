package com.mimhus.authorization.application.usecase.authorization;

import com.mimhus.authorization.domain.model.entity.Permission;
import com.mimhus.authorization.domain.model.id.ActionId;
import com.mimhus.authorization.domain.model.id.ResourceId;
import com.mimhus.authorization.domain.model.id.RoleId;
import com.mimhus.authorization.domain.service.PermissionService;
import com.mimhus.authorization.domain.service.RoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class GrantPermissionUseCase {
    private final PermissionService permissionService;
    private final RoleService roleService;

    public Permission execute(RoleId roleId, ResourceId resourceId, ActionId actionId) {
        if (!roleService.roleExist(roleId)) {
            throw new IllegalArgumentException("Role not found");
        }
        
        if (permissionService.hasPermission(roleId, resourceId, actionId)) {
            throw new IllegalArgumentException("Permission already granted");
        }
        
        return permissionService.grantPermission(roleId, resourceId, actionId);
    }
}