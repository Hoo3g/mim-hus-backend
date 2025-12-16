package com.mimhus.authorization.domain.service.impl;

import com.mimhus.authorization.domain.model.entity.Role;
import com.mimhus.authorization.domain.model.id.RoleId;
import com.mimhus.authorization.domain.repository.RoleRepository;
import com.mimhus.authorization.domain.repository.UserHasRoleRepository;
import com.mimhus.authorization.domain.service.UserHasRoleService;
import com.mimhus.shared_kernel.domain.id.UserId;

import java.util.List;
import java.util.Optional;

public class UserHasRoleServiceImpl implements UserHasRoleService {

    private final UserHasRoleRepository userHasRoleRepository;
    private final RoleRepository roleRepository;

    public UserHasRoleServiceImpl(UserHasRoleRepository userHasRoleRepository, RoleRepository roleRepository) {
        this.userHasRoleRepository = userHasRoleRepository;
        this.roleRepository = roleRepository;
    }

    @Override
    public void addRoleToUsers(List<UserId> userIds, RoleId roleId) {
        if (roleId == null || roleId.value().isBlank()) {
            return;
        }

        Optional<Role> roleExist = roleRepository.findById(roleId);
        if (roleExist.isEmpty()) {
            throw new IllegalArgumentException("Role không tồn tại: " + roleId);
        }

        for (UserId userId : userIds) {
            Optional<UserId> userIdExist = userHasRoleRepository.findUserById(userId);
            if (userIdExist.isEmpty()) {
                throw new IllegalArgumentException("UserId không tồn tại: " + userId);
            }
        }

        List<UserId> existingUser = getUserIdsOfRole(roleId);
        List<UserId> newUsers = userIds.stream()
                .filter(userId -> !existingUser.contains(userId))
                .toList();

        if (newUsers.isEmpty()) {
            userHasRoleRepository.save(userIds, roleId);
        }
    }

    @Override
    public void assignRolesToUser(UserId userId, List<RoleId> roleIds) {
        if (roleIds == null || roleIds.isEmpty()) {
            return;
        }

        for (RoleId roleId : roleIds) {
            Optional<Role> roleExist = roleRepository.findById(roleId);
            if (roleExist.isEmpty()) {
                throw new IllegalArgumentException("Role không tồn tại: " + roleId);
            }
        }

        List<RoleId> existingRoles = getRoleIdsOfUser(userId);
        List<RoleId> newRoles = roleIds.stream()
                .filter(roleId -> !existingRoles.contains(roleId))
                .toList();

        if (!newRoles.isEmpty()) {
            userHasRoleRepository.save(userId, newRoles);
        }
    }

    @Override
    public List<RoleId> getRoleIdsOfUser(UserId userId) {
        return userHasRoleRepository.getRoleIdsOfUser(userId);
    }

    @Override
    public List<UserId> getUserIdsOfRole(RoleId roleId) {
        return userHasRoleRepository.getUserIdsWithRole(roleId);
    }

    @Override
    public void removeUserFromRoles(UserId userId, List<RoleId> roleIds) {
        if (roleIds == null || roleIds.isEmpty()) {
            return;
        }

        for (RoleId roleId : roleIds) {
            if(roleHasUser(userId, roleId)) {
                userHasRoleRepository.roleRemoveUser(roleId, userId);
            }
        }
    }

    @Override
    public void removeUserFromRole(RoleId roleId, UserId userId) {
        userHasRoleRepository.roleRemoveUser(roleId, userId);
    }

    @Override
    public boolean roleHasUser(UserId userId, RoleId roleId) {
        UserId user = userHasRoleRepository.getUseIdByRole(roleId, userId);
        return user != null;
    }

    @Override
    public boolean userHasRole(UserId userId, RoleId roleId) {
        return userHasRoleRepository.isUserHasRole(userId, roleId);
    }
}
