package com.mimhus.authorization.infrastructure.repository.impl;

import com.mimhus.authorization.domain.model.entity.Permission;
import com.mimhus.authorization.domain.model.id.ActionId;
import com.mimhus.authorization.domain.model.id.PermissionId;
import com.mimhus.authorization.domain.model.id.ResourceId;
import com.mimhus.authorization.domain.model.id.RoleId;
import com.mimhus.authorization.domain.repository.PermissionRepository;
import com.mimhus.authorization.infrastructure.entity.PermissionEntity;
import com.mimhus.authorization.infrastructure.mapper.PermissionMapper;
import com.mimhus.authorization.infrastructure.repository.jpa.JpaPermissionRepositoryAdapter;
import com.mimhus.shared_kernel.infrastructure.helper.IdMapper;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

public class JpaPermissionRepositoryImpl implements PermissionRepository {

    private final JpaPermissionRepositoryAdapter permissionRepositoryAdapter;
    private final PermissionMapper permissionMapper;

    public JpaPermissionRepositoryImpl(JpaPermissionRepositoryAdapter permissionRepositoryAdapter, PermissionMapper permissionMapper) {
        this.permissionRepositoryAdapter = permissionRepositoryAdapter;
        this.permissionMapper = permissionMapper;
    }

    @Override
    public List<Permission> findAll() {
        List<PermissionEntity> entityList = permissionRepositoryAdapter.findAll();
        return permissionMapper.toDomainList(entityList);
    }

    @Override
    public List<Permission> findPermissionsByRoleId(RoleId roleId) {
        return List.of();
    }

    @Override
    public Optional<Permission> findById(PermissionId id) {
        return permissionRepositoryAdapter
                .findById(UUID.fromString(id.value()))
                .map(permissionMapper::toDomain);
    }

    @Override
    public void save(Permission permission) {
        permissionRepositoryAdapter.save(permissionMapper.toEntity(permission));
    }

    @Override
    public void deleteById (PermissionId id) {
        permissionRepositoryAdapter.deleteById(UUID.fromString(id.value()));
    }

    @Override
    public List<Object[]> findPolicyCodeByRoleIds(List<RoleId> roleIds) {
        List<UUID> roleIdList = IdMapper.toUUIDList(roleIds);
        return permissionRepositoryAdapter.findPolicyCodeByRoleIds(roleIdList);
    }

    @Override
    public Optional<Permission> findByRoleIdAndResourceIdAndActionId(RoleId roleId,
                                                                     ResourceId resourceId,
                                                                     ActionId actionId) {
        UUID roleIdUUID = UUID.fromString(roleId.value());
        UUID actionIdUUID = UUID.fromString(actionId.value());
        UUID resourceIdUUID = UUID.fromString(resourceId.value());

        return permissionRepositoryAdapter.findByRoleIdAndResourceIdAndActionId(roleIdUUID,
                resourceIdUUID,
                actionIdUUID)
                .map(permissionMapper::toDomain);
    }

    @Override
    public List<Permission> findPermissionsByResourceId(ResourceId resourceId) {
        UUID resourceIdUUID = UUID.fromString(resourceId.value());

        return permissionRepositoryAdapter.findPermissionsByResourceId(resourceIdUUID).stream()
                .map(permissionMapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public void delete(Permission permission) {
        permissionRepositoryAdapter.delete(permissionMapper.toEntity(permission));
    }

    @Override
    public void deletePermissionInList(List<Permission> permissions) {
        permissionRepositoryAdapter.deleteAll(permissionMapper.toEntityList(permissions));
    }

    @Override
    public List<Permission> findPermissionsByRoleIds(List<RoleId> roleIds) {

        List<UUID> roleIdList = IdMapper.toUUIDList(roleIds);
        List<PermissionEntity> entities = permissionRepositoryAdapter.findPermissionsByRoleIds(roleIdList);

        return permissionMapper.toDomainList(entities);
    }
}
