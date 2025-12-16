// application/service/GradeService.java
package com.mimhus.user_module.application.service;

import com.mimhus.user_module.domain.model.Grade;
import com.mimhus.user_module.domain.repository.GradeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class GradeService {
    
    private final GradeRepository gradeRepository;
    
    @Transactional(readOnly = true)
    public List<Grade> getAllGrades() {
        return gradeRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Grade> getActiveGrades() {
        return gradeRepository.findActiveGrades();
    }

    @Transactional(readOnly = true)
    public List<Grade> getGradesByLevel(String level) {
        return gradeRepository.findByLevel(level);
    }

    @Transactional(readOnly = true)
    public Grade getGradeById(UUID id) {
        return gradeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Grade not found: " + id));
    }
}