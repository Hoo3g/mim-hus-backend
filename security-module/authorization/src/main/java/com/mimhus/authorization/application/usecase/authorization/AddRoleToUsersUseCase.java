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
public class AddRoleToUsersUseCase {
    private final UserHasRoleService userHasRoleService;
    private final RoleService roleService;

    public void execute(List<UserId> userIds, RoleId roleId) {
        if (userIds == null || userIds.isEmpty()) {
            throw new IllegalArgumentException("User IDs cannot be empty");
        }
        
        if (!roleService.roleExist(roleId)) {
            throw new IllegalArgumentException("Role not found");
        }
        
        userHasRoleService.addRoleToUsers(userIds, roleId);
    }
}