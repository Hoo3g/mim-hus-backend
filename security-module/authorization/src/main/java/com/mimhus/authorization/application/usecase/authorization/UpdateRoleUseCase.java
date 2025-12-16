package com.mimhus.authorization.application.usecase.authorization;

import com.mimhus.authorization.domain.model.id.RoleId;
import com.mimhus.authorization.domain.service.RoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class UpdateRoleUseCase {
    private final RoleService roleService;

    public void execute(RoleId roleId, Optional<String> code, Optional<String> name, Optional<String> meta) {
        if (!roleService.roleExist(roleId)) {
            throw new IllegalArgumentException("Role not found");
        }
        
        if (code.isPresent() && roleService.roleExistCode(code.get())) {
            throw new IllegalArgumentException("Role code already exists");
        }
        
        roleService.updateRole(roleId, code, name, meta);
    }
}