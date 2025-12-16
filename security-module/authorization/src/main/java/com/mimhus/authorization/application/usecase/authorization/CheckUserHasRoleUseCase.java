package com.mimhus.authorization.application.usecase.authorization;

import com.mimhus.authorization.domain.model.id.RoleId;
import com.mimhus.authorization.domain.service.UserHasRoleService;
import com.mimhus.shared_kernel.domain.id.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CheckUserHasRoleUseCase {
    private final UserHasRoleService userHasRoleService;

    public boolean execute(UserId userId, RoleId roleId) {
        if (userId == null || roleId == null) {
            throw new IllegalArgumentException("User ID and Role ID cannot be null");
        }
        return userHasRoleService.userHasRole(userId, roleId);
    }
}