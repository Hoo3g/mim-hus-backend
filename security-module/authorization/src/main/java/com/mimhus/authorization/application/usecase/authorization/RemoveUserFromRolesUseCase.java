package com.mimhus.authorization.application.usecase.authorization;

import com.mimhus.authorization.domain.model.id.RoleId;
import com.mimhus.authorization.domain.service.UserHasRoleService;
import com.mimhus.shared_kernel.domain.id.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class RemoveUserFromRolesUseCase {
    private final UserHasRoleService userHasRoleService;

    public void execute(UserId userId, List<RoleId> roleIds) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }
        
        if (roleIds == null || roleIds.isEmpty()) {
            throw new IllegalArgumentException("Role IDs cannot be empty");
        }
        
        userHasRoleService.removeUserFromRoles(userId, roleIds);
    }
}