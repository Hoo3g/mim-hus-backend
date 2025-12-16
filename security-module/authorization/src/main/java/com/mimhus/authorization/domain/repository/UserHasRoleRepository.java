package com.mimhus.authorization.domain.repository;

import com.mimhus.authorization.domain.model.entity.Role;
import com.mimhus.authorization.domain.model.entity.UserHasRole;
import com.mimhus.authorization.domain.model.id.RoleId;
import com.mimhus.shared_kernel.domain.id.UserId;

import java.util.List;
import java.util.Optional;

public interface UserHasRoleRepository {

    boolean isUserHasRole(UserId userId, RoleId roleId);

    List<RoleId> getRoleIdsOfUser(UserId userId);
//    List<User> getUsersWithRole(Long roleId);
    List<Role> getRolesOfUser(Long userId);
    List<Long> getRoleIdsOfUser(Long userId);
    List<UserId> getUserIdsWithRole(RoleId roleId);

    // Role operations
    void roleAddUser(RoleId roleId, UserId userId);
    void roleAddUsers(RoleId roleId, List<UserId> userIds);
    void roleRemoveUser(RoleId roleId, UserId userId);
    void roleRemoveUsers(RoleId roleId, List<UserId> userIds);

    // User operations
    void userAddRole(UserId userId, RoleId roleId);
    void userAddRoles(UserId userId, List<RoleId> roleIds);
    void userRemoveRole(UserId userId, RoleId roleId);
    void userRemoveRoles(UserId userId, List<RoleId> roleIds);

    // Count operations
    int countUsersWithRole(RoleId roleId);
    int countRolesOfUser(UserId userId);

    void save(UserId userId, List<RoleId> newRoles);
    void save(List<UserId> userIds, RoleId roleId);
    void save(UserHasRole userHasRole);
    Optional<Role> getRoleOfUser(UserId userId, RoleId roleId);

    UserId getUseIdByRole(RoleId roleId, UserId userId);

    Optional<UserId> findUserById(UserId userId);

    List<RoleId> findRoleIdsByUserId(UserId userId);
}
