package com.mimhus.authorization.application.usecase.authorization;

import com.mimhus.authorization.domain.model.id.RoleId;
import com.mimhus.authorization.domain.service.UserHasRoleService;
import com.mimhus.shared_kernel.domain.id.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class GetUserRolesUseCase {
    private final UserHasRoleService userHasRoleService;

    public List<RoleId> execute(UserId userId) {
        if (userId == null) {
            throw new IllegalArgumentException("UserId cannot be null");
        }
        return userHasRoleService.getRoleIdsOfUser(userId);
    }
}