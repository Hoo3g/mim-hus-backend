package com.mimhus.authorization.infrastructure.repository.jpa;

import com.mimhus.authorization.infrastructure.entity.UserHasRoleEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface JpaUserHasRoleRepositoryAdapter extends JpaRepository<UserHasRoleEntity, UUID> {

    @Query("SELECT u.roleId FROM UserHasRoleEntity u WHERE u.userId = :userId")
    List<UUID> findRoleIdsByUserId(@Param("userId") UUID userId);
}
