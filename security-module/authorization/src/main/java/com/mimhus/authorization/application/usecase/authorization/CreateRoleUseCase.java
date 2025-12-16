package com.mimhus.authorization.application.usecase.authorization;

import com.mimhus.authorization.domain.service.RoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CreateRoleUseCase {
    private final RoleService roleService;

    public void execute(String code, String name, String meta) {
        if (roleService.roleExistCode(code)) {
            throw new IllegalArgumentException("Role with code " + code + " already exists");
        }
        roleService.createRole(code, name, meta);
    }
}