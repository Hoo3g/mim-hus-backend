package com.mimhus.authorization.infrastructure.repository.impl;

import com.mimhus.authorization.domain.model.entity.Role;
import com.mimhus.authorization.domain.model.entity.UserHasRole;
import com.mimhus.authorization.domain.model.id.RoleId;
import com.mimhus.authorization.domain.repository.UserHasRoleRepository;
import com.mimhus.authorization.infrastructure.entity.UserHasRoleEntity;
import com.mimhus.authorization.infrastructure.repository.jpa.JpaUserHasRoleRepositoryAdapter;
import com.mimhus.shared_kernel.domain.id.UserId;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Repository
public class JpaUserHasRoleRepositoryImpl implements UserHasRoleRepository {

    private final JpaUserHasRoleRepositoryAdapter jpaRepository;

    public JpaUserHasRoleRepositoryImpl(JpaUserHasRoleRepositoryAdapter jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public boolean isUserHasRole(UserId userId, RoleId roleId) {
        return false;
    }

    @Override
    public List<RoleId> getRoleIdsOfUser(UserId userId) {
        return jpaRepository.findRoleIdsByUserId(UUID.fromString(userId.value()))
                .stream()
                .map(role -> RoleId.of(role.toString()))
                .collect(Collectors.toList());
    }

    @Override
    public List<Role> getRolesOfUser(Long userId) {
        return List.of();
    }

    @Override
    public List<Long> getRoleIdsOfUser(Long userId) {
        return List.of();
    }

    @Override
    public List<UserId> getUserIdsWithRole(RoleId roleId) {
        return List.of();
    }

    @Override
    public void roleAddUser(RoleId roleId, UserId userId) {

    }

    @Override
    public void roleAddUsers(RoleId roleId, List<UserId> userIds) {

    }

    @Override
    public void roleRemoveUser(RoleId roleId, UserId userId) {

    }

    @Override
    public void roleRemoveUsers(RoleId roleId, List<UserId> userIds) {

    }

    @Override
    public void userAddRole(UserId userId, RoleId roleId) {

    }

    @Override
    public void userAddRoles(UserId userId, List<RoleId> roleIds) {

    }

    @Override
    public void userRemoveRole(UserId userId, RoleId roleId) {

    }

    @Override
    public void userRemoveRoles(UserId userId, List<RoleId> roleIds) {

    }

    @Override
    public int countUsersWithRole(RoleId roleId) {
        return 0;
    }

    @Override
    public int countRolesOfUser(UserId userId) {
        return 0;
    }

    @Override
    public void save(UserId userId, List<RoleId> newRoles) {

    }

    @Override
    public void save(List<UserId> userIds, RoleId roleId) {

    }

    @Override
    public void save(UserHasRole userHasRole) {
        jpaRepository.save(toEntity(userHasRole));
    }

    @Override
    public Optional<Role> getRoleOfUser(UserId userId, RoleId roleId) {
        return Optional.empty();
    }

    @Override
    public UserId getUseIdByRole(RoleId roleId, UserId userId) {
        return null;
    }

    @Override
    public Optional<UserId> findUserById(UserId userId) {
        return Optional.empty();
    }

    @Override
    public List<RoleId> findRoleIdsByUserId(UserId userId) {
        return List.of();
    }

    private UserHasRoleEntity toEntity(UserHasRole domain) {
        if (domain == null) return null;

        return UserHasRoleEntity.builder()
                .roleId(UUID.fromString(domain.getRoleId().value()))
                .userId(UUID.fromString(domain.getUserId().value()))
                .build();
    }
}
