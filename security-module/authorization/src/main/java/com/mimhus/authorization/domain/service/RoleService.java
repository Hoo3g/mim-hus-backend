package com.mimhus.authorization.domain.service;

import com.mimhus.authorization.domain.model.entity.Role;
import com.mimhus.authorization.domain.model.id.RoleId;

import java.util.List;
import java.util.Optional;

public interface RoleService {
    boolean roleExist(RoleId roleId);
    boolean roleExistCode(String code);

    List<Role> getAllRoles();

    void deleteRole(RoleId roleId);
    void createRole(String code, String name, String meta);
    void updateRole(RoleId roleId, Optional<String> code, Optional<String> name, Optional<String> meta);
}
