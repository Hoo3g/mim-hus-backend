package com.mimhus.authorization.domain.service;

import com.mimhus.authorization.domain.model.id.RoleId;
import com.mimhus.shared_kernel.domain.id.UserId;

import java.util.List;

public interface UserHasRoleService {

    void addRoleToUsers(List<UserId> userIds, RoleId roleId);
    void assignRolesToUser(UserId userId, List<RoleId> roleIds);

    List<RoleId> getRoleIdsOfUser(UserId userId);
    List<UserId> getUserIdsOfRole(RoleId roleId);

    void removeUserFromRoles(UserId userId, List<RoleId> roleIds);
    void removeUserFromRole(RoleId roleId, UserId userId);

    boolean roleHasUser(UserId userId, RoleId roleId);
    boolean userHasRole(UserId userId, RoleId roleId);
}
