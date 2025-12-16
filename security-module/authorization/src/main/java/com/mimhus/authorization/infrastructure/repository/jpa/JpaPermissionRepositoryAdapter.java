package com.mimhus.authorization.infrastructure.repository.jpa;

import com.mimhus.authorization.infrastructure.entity.PermissionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface JpaPermissionRepositoryAdapter extends JpaRepository<PermissionEntity, UUID> {

    @Query("""
        SELECT p.roleId, p.resourceId, p.actionId
        FROM PermissionEntity p
        WHERE p.roleId IN :roleIds
    """)
    List<Object[]> findPolicyCodeByRoleIds(@Param("roleIds") List<UUID> roleIds);

    @Query("""
        SELECT p FROM PermissionEntity p
        WHERE p.roleId =: roleId
            AND p.actionId =: actionId
            AND p.resourceId =: resourceId
        """)
    Optional<PermissionEntity> findByRoleIdAndResourceIdAndActionId (
            @Param("roleId") UUID roleId,
            @Param("resourceId") UUID resourceId,
            @Param("actionId") UUID actionId);


    @Query("""
            SELECT p
            FROM PermissionEntity p
            WHERE p.resourceId =: resourceId
            """)
    List<PermissionEntity> findPermissionsByResourceId(@Param("resourceId") UUID resourceIdUUID);

    @Query("""
            SELECT p
            FROM PermissionEntity p
            WHERE p.roleId IN :rolesIds
            """)
    List<PermissionEntity> findPermissionsByRoleIds(@Param("roleIds") List<UUID> roleIdList);
}
