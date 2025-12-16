package com.mimhus.authorization.domain.repository;

import com.mimhus.authorization.domain.model.entity.Role;
import com.mimhus.authorization.domain.model.id.RoleId;
import com.mimhus.shared_kernel.domain.id.UserId;

import java.util.List;
import java.util.Optional;

public interface RoleRepository {

    Optional<Role> findById (RoleId id);
    Optional<Role> findByCode (String code);

    boolean existsByCode(String code);

    List<Role> findAll();

    List<Role> findRolesByUserId(UserId userId);

    void save (Role role);
    void delete (RoleId id);

}
