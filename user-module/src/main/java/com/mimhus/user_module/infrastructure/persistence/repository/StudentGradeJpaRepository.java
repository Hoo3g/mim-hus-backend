// infrastructure/persistence/repository/StudentGradeJpaRepository.java
package com.mimhus.user_module.infrastructure.persistence.repository;

import com.mimhus.user_module.infrastructure.persistence.entity.StudentGradeEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface StudentGradeJpaRepository extends JpaRepository<StudentGradeEntity, StudentGradeEntity.StudentGradeId> {
    
    List<StudentGradeEntity> findByStudentId(UUID studentId);
    
    List<StudentGradeEntity> findByGradeId(UUID gradeId);
    
    void deleteByStudentId(UUID studentId);
    
    void deleteByStudentIdAndGradeId(UUID studentId, UUID gradeId);
    
    boolean existsByStudentIdAndGradeId(UUID studentId, UUID gradeId);
    
    @Query("SELECT DISTINCT tg.studentId FROM StudentGradeEntity tg WHERE tg.gradeId = :gradeId")
    List<UUID> findStudentIdsByGradeId(@Param("gradeId") UUID gradeId);

    long countByGradeId(UUID gradeId);

    List<UUID> findStudentIdsByGradeIdIn(List<UUID> gradeIds);
}