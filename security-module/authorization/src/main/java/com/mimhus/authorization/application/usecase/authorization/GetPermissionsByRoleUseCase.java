package com.mimhus.authorization.application.usecase.authorization;

import com.mimhus.authorization.domain.model.entity.Permission;
import com.mimhus.authorization.domain.model.id.RoleId;
import com.mimhus.authorization.domain.service.PermissionService;
import com.mimhus.authorization.domain.service.RoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class GetPermissionsByRoleUseCase {
    private final PermissionService permissionService;
    private final RoleService roleService;

    public List<Permission> execute(RoleId roleId) {
        if (!roleService.roleExist(roleId)) {
            throw new IllegalArgumentException("Role not found");
        }
        return permissionService.getPermissionsByRole(roleId);
    }
}