package com.mimhus.authorization.application.usecase.authorization;

import com.mimhus.authorization.domain.model.id.RoleId;
import com.mimhus.authorization.domain.service.RoleService;
import com.mimhus.authorization.domain.service.UserHasRoleService;
import com.mimhus.shared_kernel.domain.id.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class AssignRolesToUserUseCase {
    private final UserHasRoleService userHasRoleService;
    private final RoleService roleService;

    public void execute(UserId userId, List<RoleId> roleIds) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }
        
        if (roleIds == null || roleIds.isEmpty()) {
            throw new IllegalArgumentException("Role IDs cannot be empty");
        }
        
        // Verify all roles exist
        for (RoleId roleId : roleIds) {
            if (!roleService.roleExist(roleId)) {
                throw new IllegalArgumentException("Role not found: " + roleId);
            }
        }
        
        userHasRoleService.assignRolesToUser(userId, roleIds);
    }
}