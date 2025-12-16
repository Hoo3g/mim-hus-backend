package com.mimhus.authorization.application.usecase.authorization;

import com.mimhus.authorization.domain.model.entity.Role;
import com.mimhus.authorization.domain.service.RoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class GetAllRolesUseCase {
    private final RoleService roleService;

    public List<Role> execute() {
        return roleService.getAllRoles();
    }
}