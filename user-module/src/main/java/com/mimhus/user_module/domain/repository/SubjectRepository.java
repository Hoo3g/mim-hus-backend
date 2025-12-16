// domain/repository/SubjectRepository.java
package com.mimhus.user_module.domain.repository;

import com.mimhus.user_module.domain.model.Subject;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SubjectRepository {
    
    Optional<Subject> findById(UUID id);
    
    Optional<Subject> findByCode(String code);
    
    List<Subject> findAll();
    
    List<Subject> findByCategory(String category);
    
    List<Subject> findActiveSubjects();
    
    boolean existsById(UUID id);
    
    Subject save(Subject subject);
}