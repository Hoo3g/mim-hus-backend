// infrastructure/persistence/repository/StudentSubjectJpaRepository.java
package com.mimhus.user_module.infrastructure.persistence.repository;

import com.mimhus.user_module.infrastructure.persistence.entity.StudentSubjectEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface StudentSubjectJpaRepository extends JpaRepository<StudentSubjectEntity, StudentSubjectEntity.StudentSubjectId> {
    
    List<StudentSubjectEntity> findByStudentId(UUID studentId);
    
    List<StudentSubjectEntity> findBySubjectId(UUID subjectId);
    
    void deleteByStudentId(UUID studentId);
    
    void deleteByStudentIdAndSubjectId(UUID studentId, UUID subjectId);
    
    boolean existsByStudentIdAndSubjectId(UUID studentId, UUID subjectId);
    
    @Query("SELECT DISTINCT ts.studentId FROM StudentSubjectEntity ts WHERE ts.subjectId = :subjectId")
    List<UUID> findStudentIdsBySubjectId(@Param("subjectId") UUID subjectId);

    Optional<Object> findByStudentIdAndSubjectId(UUID studentEntityId, UUID subjectId);

    long countBySubjectId(UUID subjectId);

    List<UUID> findStudentIdsBySubjectIdIn(List<UUID> subjectIds);
}