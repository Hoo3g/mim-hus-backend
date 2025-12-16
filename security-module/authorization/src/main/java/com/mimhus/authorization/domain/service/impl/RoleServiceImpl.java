package com.mimhus.authorization.domain.service.impl;

import com.mimhus.authorization.domain.model.entity.Role;
import com.mimhus.authorization.domain.model.id.RoleId;
import com.mimhus.authorization.domain.repository.RoleRepository;
import com.mimhus.authorization.domain.service.RoleService;

import java.util.List;
import java.util.Optional;

public class RoleServiceImpl implements RoleService {

    private final RoleRepository roleRepository;

    public RoleServiceImpl(RoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }

    @Override
    public boolean roleExist(RoleId roleId) {
        Optional<Role> role = roleRepository.findById(roleId);
        return role.isPresent();
    }

    @Override
    public boolean roleExistCode(String code) {
        Optional<Role> role = roleRepository.findByCode(code);
        return role.isPresent();
    }

    @Override
    public List<Role> getAllRoles() {
        return roleRepository.findAll();
    }

    @Override
    public void deleteRole(RoleId roleId) {
        roleRepository.delete(roleId);
    }

    @Override
    public void createRole(String code, String name, String meta) {
        if (roleExistCode(code)) {
            throw new IllegalArgumentException("Code already exits");
        }
        Role role = Role.builder()
                .id(RoleId.generate())
                .code(code)
                .name(name)
                .meta(meta)
                .build();
        roleRepository.save(role);
    }

    @Override
    public void updateRole(RoleId roleId, Optional<String> code, Optional<String> name, Optional<String> meta) {
        Role role = roleRepository.findById(roleId)
                .orElseThrow(() -> new IllegalArgumentException("Role not found: " + roleId));

        code.ifPresent(role::changeCode);
        name.ifPresent(role::changeName);
        meta.ifPresent(role::updateMeta);

        roleRepository.save(role);
    }
}
