package com.mimhus.authorization.infrastructure.repository.jpa;

import com.mimhus.authorization.infrastructure.entity.RoleEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface JpaRoleRepositoryAdapter extends JpaRepository<RoleEntity, UUID>{
    
    Optional<RoleEntity> findByCode(String code);
    
    @Query("""
        SELECT r FROM RoleEntity r
        JOIN UserHasRoleEntity ur ON ur.roleId = r.id
        WHERE ur.userId = :userId
        """)
    List<RoleEntity> findByUserId(@Param("userId") UUID userId);
    
    boolean existsByCode(String code);
}