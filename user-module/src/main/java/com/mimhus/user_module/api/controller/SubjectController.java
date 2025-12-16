// presentation/rest/SubjectController.java
package com.mimhus.user_module.api.controller;

import com.mimhus.user_module.application.dto.SubjectResponse;
import com.mimhus.user_module.application.service.SubjectService;
import com.mimhus.user_module.domain.model.Subject;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/subjects")
@RequiredArgsConstructor
public class SubjectController {
    
    private final SubjectService subjectService;
    
    @GetMapping
    public ResponseEntity<List<SubjectResponse>> getAllSubjects(
            @RequestParam(required = false, defaultValue = "true", value = "activeOnly") boolean activeOnly
    ) {
        List<Subject> subjects = activeOnly 
                ? subjectService.getActiveSubjects() 
                : subjectService.getAllSubjects();
        
        List<SubjectResponse> response = subjects.stream()
                .map(this::toResponse)
                .toList();
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<SubjectResponse> getSubjectById(@PathVariable UUID id) {
        Subject subject = subjectService.getSubjectById(id);
        return ResponseEntity.ok(toResponse(subject));
    }
    
    @GetMapping("/category/{category}")
    public ResponseEntity<List<SubjectResponse>> getSubjectsByCategory(
            @PathVariable String category
    ) {
        List<Subject> subjects = subjectService.getSubjectsByCategory(category);
        
        List<SubjectResponse> response = subjects.stream()
                .map(this::toResponse)
                .toList();
        
        return ResponseEntity.ok(response);
    }
    
    private SubjectResponse toResponse(Subject subject) {
        return SubjectResponse.builder()
                .id(subject.getId())
                .code(subject.getCode())
                .name(subject.getName())
                .description(subject.getDescription())
                .category(subject.getCategory())
                .isActive(subject.isActive())
                .displayOrder(subject.getDisplayOrder())
                .build();
    }
}