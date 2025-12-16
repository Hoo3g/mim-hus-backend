package com.mimhus.authorization.application.usecase.authorization;

import com.mimhus.authorization.domain.model.id.ActionId;
import com.mimhus.authorization.domain.model.id.ResourceId;
import com.mimhus.authorization.domain.model.id.RoleId;
import com.mimhus.authorization.domain.service.PermissionService;
import com.mimhus.authorization.domain.service.UserHasRoleService;
import com.mimhus.shared_kernel.domain.id.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class CheckUserPermissionUseCase {
    private final UserHasRoleService userHasRoleService;
    private final PermissionService permissionService;

    public boolean execute(UserId userId, ResourceId resourceId, ActionId actionId) {
        if (userId == null || resourceId == null || actionId == null) {
            throw new IllegalArgumentException("Parameters cannot be null");
        }
        
        List<RoleId> userRoles = userHasRoleService.getRoleIdsOfUser(userId);
        
        if (userRoles.isEmpty()) {
            return false;
        }
        
        // Check if any of the user's roles has the required permission
        for (RoleId roleId : userRoles) {
            if (permissionService.hasPermission(roleId, resourceId, actionId)) {
                return true;
            }
        }
        
        return false;
    }
}