// infrastructure/persistence/adapter/SubjectRepositoryImpl.java
package com.mimhus.user_module.infrastructure.persistence.repository.impl;

import com.mimhus.user_module.domain.model.Subject;
import com.mimhus.user_module.domain.repository.SubjectRepository;
import com.mimhus.user_module.infrastructure.persistence.mapper.SubjectMapper;
import com.mimhus.user_module.infrastructure.persistence.repository.SubjectJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class SubjectRepositoryImpl implements SubjectRepository {
    
    private final SubjectJpaRepository subjectJpaRepository;
    private final SubjectMapper subjectMapper;
    
    @Override
    public Optional<Subject> findById(UUID id) {
        return subjectJpaRepository.findById(id)
                .map(subjectMapper::toDomain);
    }
    
    @Override
    public Optional<Subject> findByCode(String code) {
        return subjectJpaRepository.findByCode(code)
                .map(subjectMapper::toDomain);
    }
    
    @Override
    public List<Subject> findAll() {
        return subjectJpaRepository.findAllByOrderByDisplayOrderAsc()
                .stream()
                .map(subjectMapper::toDomain)
                .toList();
    }
    
    @Override
    public List<Subject> findByCategory(String category) {
        return subjectJpaRepository.findByCategory(category)
                .stream()
                .map(subjectMapper::toDomain)
                .toList();
    }
    
    @Override
    public List<Subject> findActiveSubjects() {
        return subjectJpaRepository.findByIsActiveTrue()
                .stream()
                .map(subjectMapper::toDomain)
                .toList();
    }
    
    @Override
    public boolean existsById(UUID id) {
        return subjectJpaRepository.existsById(id);
    }
    
    @Override
    public Subject save(Subject subject) {
        var entity = subjectMapper.toEntity(subject);
        var saved = subjectJpaRepository.save(entity);
        return subjectMapper.toDomain(saved);
    }
}