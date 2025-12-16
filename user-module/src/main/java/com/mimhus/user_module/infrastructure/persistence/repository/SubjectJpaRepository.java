// infrastructure/persistence/repository/SubjectJpaRepository.java
package com.mimhus.user_module.infrastructure.persistence.repository;

import com.mimhus.user_module.infrastructure.persistence.entity.SubjectEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface SubjectJpaRepository extends JpaRepository<SubjectEntity, UUID> {
    
    Optional<SubjectEntity> findByCode(String code);
    
    List<SubjectEntity> findByCategory(String category);
    
    List<SubjectEntity> findByIsActiveTrue();
    
    List<SubjectEntity> findAllByOrderByDisplayOrderAsc();
}