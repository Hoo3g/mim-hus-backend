package com.mimhus.authorization.domain.service.impl;

import com.mimhus.authorization.domain.model.entity.Permission;
import com.mimhus.authorization.domain.model.id.ActionId;
import com.mimhus.authorization.domain.model.id.ResourceId;
import com.mimhus.authorization.domain.model.id.RoleId;
import com.mimhus.authorization.domain.repository.ActionRepository;
import com.mimhus.authorization.domain.repository.PermissionRepository;
import com.mimhus.authorization.domain.repository.ResourceRepository;
import com.mimhus.authorization.domain.repository.UserHasRoleRepository;
import com.mimhus.authorization.domain.service.AuthorizationService;
import com.mimhus.shared_kernel.domain.id.UserId;

import java.util.List;

public class AuthorizationServiceImpl implements AuthorizationService {
    private final PermissionRepository permissionRepository;
    private final UserHasRoleRepository userHasRoleRepository;
    private final ResourceRepository resourceRepository;
    private final ActionRepository actionRepository;

    public AuthorizationServiceImpl(PermissionRepository permissionRepository, UserHasRoleRepository userHasRoleRepository, ResourceRepository resourceRepository, ActionRepository actionRepository) {
        this.permissionRepository = permissionRepository;
        this.userHasRoleRepository = userHasRoleRepository;
        this.resourceRepository = resourceRepository;
        this.actionRepository = actionRepository;
    }

    @Override
    public boolean hasPermission(UserId userId, ResourceId resourceId, ActionId actionId) {
        List<RoleId> roleIds = userHasRoleRepository.getRoleIdsOfUser(userId);

        if (roleIds.isEmpty()) {
            return false;
        }

        List<Permission> permissions = permissionRepository.findPermissionsByRoleIds(roleIds);

        if (permissions.isEmpty()) {
            return false;
        }

        return permissions.stream()
                .anyMatch(permission -> permission.matches(resourceId, actionId));
    }

    @Override
    public List<String> getRolesForUser(UserId userId) {
        List<RoleId> roleIds = userHasRoleRepository.findRoleIdsByUserId(userId);
        return roleIds.stream().map(RoleId::value).toList();
    }

    @Override
    public List<String> getPermissionsForUser(UserId userId) {
        List<RoleId> roleIds = userHasRoleRepository.findRoleIdsByUserId(userId);
        if (roleIds.isEmpty()) return List.of();

        List<Object[]> permissions = permissionRepository.findPolicyCodeByRoleIds(roleIds);
        return permissions.stream()
                .map(obj -> obj[1] + ":" + obj[2]) // resource:action
                .distinct()
                .toList();
    }

//    @Override
//    public Map<String, List<String>> getPermissionsForUser(UserId userId) {
//        List<RoleId> roleIds = userHasRoleRepository.findRoleIdsByUserId(userId);
//        if (roleIds.isEmpty()) {
//            return Map.of();
//        }
//
//        List<Permission> permissions = permissionRepository.findPermissionsByRoleIds(roleIds);
//
//        // map id -> code cho resource/action
//        Map<ResourceId, String> resourceMap = resourceRepository.findAll().stream()
//                .collect(Collectors.toMap(Resource::getId, Resource::getCode));
//
//        Map<ActionId, String> actionMap = actionRepository.findAll().stream()
//                .collect(Collectors.toMap(Action::getId, Action::getCode));
//
//        return permissions.stream()
//                .collect(Collectors.groupingBy(
//                        p -> resourceMap.get(p.getResourceId()),
//                        Collectors.mapping(p -> actionMap.get(p.getActionId()), Collectors.toList())
//                ));
//    }

}