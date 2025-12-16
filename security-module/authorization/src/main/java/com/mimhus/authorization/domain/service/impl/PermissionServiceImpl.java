package com.mimhus.authorization.domain.service.impl;

import com.mimhus.authorization.domain.exception.PermissionAlreadyExistsException;
import com.mimhus.authorization.domain.exception.PermissionNotFoundException;
import com.mimhus.authorization.domain.model.entity.Permission;
import com.mimhus.authorization.domain.model.id.ActionId;
import com.mimhus.authorization.domain.model.id.PermissionId;
import com.mimhus.authorization.domain.model.id.ResourceId;
import com.mimhus.authorization.domain.model.id.RoleId;
import com.mimhus.authorization.domain.repository.PermissionRepository;
import com.mimhus.authorization.domain.service.PermissionService;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public class PermissionServiceImpl implements PermissionService {
    
    private final PermissionRepository permissionRepository;
    
    public PermissionServiceImpl(PermissionRepository permissionRepository) {
        this.permissionRepository = permissionRepository;
    }

    @Override
    public List<String> getPoliciesByRole(List<RoleId> roleIds) {
        List<Object[]> permissions = permissionRepository.findPolicyCodeByRoleIds(roleIds);

        if (permissions.isEmpty()) {
            return null;
        }

        return permissions.stream()
                .map(permission -> permission[1] + ":" + permission[2])
                .distinct()
                .toList();
    }

    @Override
    public Permission grantPermission(RoleId roleId, ResourceId resourceId, ActionId actionId) {
        Optional<Permission> existing = permissionRepository
            .findByRoleIdAndResourceIdAndActionId(roleId, resourceId, actionId);
        
        if (existing.isEmpty()) {
            throw new PermissionAlreadyExistsException(roleId, resourceId, actionId);
        }

        Permission permission = Permission.create(
            PermissionId.generate(),
            roleId,
            resourceId,
            actionId,
            Instant.now()
        );

        permissionRepository.save(permission);

        return permission;
    }
    
    @Override
    public void revokePermission(PermissionId permissionId) {
        Permission permission = permissionRepository.findById(permissionId)
            .orElseThrow(() -> new PermissionNotFoundException(permissionId));
        
        permissionRepository.delete(permission);
    }
    
    @Override
    public void revokePermission(RoleId roleId, ResourceId resourceId, ActionId actionId) {
        Permission permission = permissionRepository
            .findByRoleIdAndResourceIdAndActionId(roleId, resourceId, actionId)
            .orElseThrow(() -> new PermissionNotFoundException(roleId, resourceId, actionId));
        
        permissionRepository.delete(permission);
    }
    
    @Override
    public boolean hasPermission(RoleId roleId, ResourceId resourceId, ActionId actionId) {
        return permissionRepository
            .findByRoleIdAndResourceIdAndActionId(roleId, resourceId, actionId)
            .isPresent();
    }
    
    @Override
    public List<Permission> getPermissionsByRole(RoleId roleId) {
        return permissionRepository.findPermissionsByRoleId(roleId);
    }
    
    @Override
    public List<Permission> getPermissionsByResource(ResourceId resourceId) {
        return permissionRepository.findPermissionsByResourceId(resourceId);
    }
    
    @Override
    public void revokeAllPermissionsOfRole(RoleId roleId) {
        List<Permission> permissions = permissionRepository.findPermissionsByRoleId(roleId);
        
        if (permissions.isEmpty()) {
            return;
        }
        permissionRepository.deletePermissionInList(permissions);
    }
    
    @Override
    public void revokeAllPermissionsOfResource(ResourceId resourceId) {
        List<Permission> permissions = permissionRepository.findPermissionsByResourceId(resourceId);
        
        if (permissions.isEmpty()) {
            return;
        }
        permissionRepository.deletePermissionInList(permissions);

    }
}