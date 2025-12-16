package com.mimhus.authorization.application.usecase.authorization;

import com.mimhus.authorization.domain.model.id.RoleId;
import com.mimhus.authorization.domain.service.PermissionService;
import com.mimhus.authorization.domain.service.RoleService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DeleteRoleUseCase {
    private final RoleService roleService;
    private final PermissionService permissionService;

    @Transactional
    public void execute(RoleId roleId) {
        if (!roleService.roleExist(roleId)) {
            throw new IllegalArgumentException("Role not found");
        }
        
        // Revoke all permissions before deleting role
        permissionService.revokeAllPermissionsOfRole(roleId);
        roleService.deleteRole(roleId);
    }
}