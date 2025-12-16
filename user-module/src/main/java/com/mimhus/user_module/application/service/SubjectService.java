// application/service/SubjectService.java
package com.mimhus.user_module.application.service;

import com.mimhus.user_module.domain.model.Subject;
import com.mimhus.user_module.domain.repository.SubjectRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SubjectService {
    
    private final SubjectRepository subjectRepository;
    
    @Transactional(readOnly = true)
    public List<Subject> getAllSubjects() {
        return subjectRepository.findAll();
    }
    
    @Transactional(readOnly = true)
    public List<Subject> getActiveSubjects() {
        return subjectRepository.findActiveSubjects();
    }
    
    @Transactional(readOnly = true)
    public List<Subject> getSubjectsByCategory(String category) {
        return subjectRepository.findByCategory(category);
    }
    
    @Transactional(readOnly = true)
    public Subject getSubjectById(UUID id) {
        return subjectRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Subject not found: " + id));
    }
}