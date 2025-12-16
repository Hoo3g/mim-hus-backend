package com.mimhus.authorization.domain.repository;

import com.mimhus.authorization.domain.model.entity.Permission;
import com.mimhus.authorization.domain.model.id.ActionId;
import com.mimhus.authorization.domain.model.id.PermissionId;
import com.mimhus.authorization.domain.model.id.ResourceId;
import com.mimhus.authorization.domain.model.id.RoleId;

import java.util.List;
import java.util.Optional;

public interface PermissionRepository {

    List<Permission> findAll();
    List<Permission> findPermissionsByRoleId(RoleId roleId);
    Optional<Permission> findById (PermissionId id);
    void save(Permission permission);
    void deleteById(PermissionId id);

//    boolean existsByRoleIdAndResourceIdAndActionId(
//            RoleId roleId,
//            ResourceId resourceId,
//            ActionId actionId
//    );
    List<Object[]> findPolicyCodeByRoleIds(List<RoleId> roleIds);

    Optional<Permission> findByRoleIdAndResourceIdAndActionId(
            RoleId roleId, ResourceId resourceId, ActionId actionId);

    List<Permission> findPermissionsByResourceId(ResourceId resourceId);

    void delete(Permission permission);
    void deletePermissionInList(List<Permission> permissions);

    List<Permission> findPermissionsByRoleIds(List<RoleId> roleIds);
}
