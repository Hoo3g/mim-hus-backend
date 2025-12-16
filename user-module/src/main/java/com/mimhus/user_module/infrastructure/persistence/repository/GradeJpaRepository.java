// infrastructure/persistence/repository/GradeJpaRepository.java
package com.mimhus.user_module.infrastructure.persistence.repository;

import com.mimhus.user_module.infrastructure.persistence.entity.GradeEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface GradeJpaRepository extends JpaRepository<GradeEntity, UUID> {
    
    Optional<GradeEntity> findByCode(String code);
    
    List<GradeEntity> findByLevel(String level);
    
    List<GradeEntity> findByIsActiveTrue();
    
    List<GradeEntity> findAllByOrderByDisplayOrderAsc();
}