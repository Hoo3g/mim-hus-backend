// infrastructure/persistence/adapter/GradeRepositoryImpl.java
package com.mimhus.user_module.infrastructure.persistence.repository.impl;

import com.mimhus.user_module.domain.model.Grade;
import com.mimhus.user_module.domain.repository.GradeRepository;
import com.mimhus.user_module.infrastructure.persistence.mapper.GradeMapper;
import com.mimhus.user_module.infrastructure.persistence.repository.GradeJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class GradeRepositoryImpl implements GradeRepository {
    
    private final GradeJpaRepository gradeJpaRepository;
    private final GradeMapper gradeMapper;
    
    @Override
    public Optional<Grade> findById(UUID id) {
        return gradeJpaRepository.findById(id)
                .map(gradeMapper::toDomain);
    }
    
    @Override
    public Optional<Grade> findByCode(String code) {
        return gradeJpaRepository.findByCode(code)
                .map(gradeMapper::toDomain);
    }
    
    @Override
    public List<Grade> findAll() {
        return gradeJpaRepository.findAllByOrderByDisplayOrderAsc()
                .stream()
                .map(gradeMapper::toDomain)
                .toList();
    }
    
    @Override
    public List<Grade> findByLevel(String level) {
        return gradeJpaRepository.findByLevel(level)
                .stream()
                .map(gradeMapper::toDomain)
                .toList();
    }
    
    @Override
    public List<Grade> findActiveGrades() {
        return gradeJpaRepository.findByIsActiveTrue()
                .stream()
                .map(gradeMapper::toDomain)
                .toList();
    }
    
    @Override
    public boolean existsById(UUID id) {
        return gradeJpaRepository.existsById(id);
    }
    
    @Override
    public Grade save(Grade grade) {
        var entity = gradeMapper.toEntity(grade);
        var saved = gradeJpaRepository.save(entity);
        return gradeMapper.toDomain(saved);
    }
}