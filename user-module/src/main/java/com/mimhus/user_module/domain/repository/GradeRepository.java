// domain/repository/GradeRepository.java
package com.mimhus.user_module.domain.repository;

import com.mimhus.user_module.domain.model.Grade;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface GradeRepository {
    
    Optional<Grade> findById(UUID id);
    
    Optional<Grade> findByCode(String code);
    
    List<Grade> findAll();
    
    List<Grade> findByLevel(String level);
    
    List<Grade> findActiveGrades();
    
    boolean existsById(UUID id);
    
    Grade save(Grade grade);
}