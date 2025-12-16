package com.mimhus.authorization.application.usecase.authorization;

import com.mimhus.authorization.domain.model.id.RoleId;
import com.mimhus.authorization.domain.service.PermissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class GetPoliciesByRolesUseCase {
    private final PermissionService permissionService;

    public List<String> execute(List<RoleId> roleIds) {
        if (roleIds == null || roleIds.isEmpty()) {
            throw new IllegalArgumentException("Role IDs cannot be empty");
        }
        return permissionService.getPoliciesByRole(roleIds);
    }
}