// presentation/rest/GradeController.java
package com.mimhus.user_module.api.controller;

import com.mimhus.user_module.application.dto.GradeResponse;
import com.mimhus.user_module.application.service.GradeService;
import com.mimhus.user_module.domain.model.Grade;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/grades")
@RequiredArgsConstructor
public class GradeController {
    
    private final GradeService gradeService;
    
    @GetMapping
    public ResponseEntity<List<GradeResponse>> getAllGrades(
            @RequestParam(required = false, defaultValue = "true") boolean activeOnly
    ) {
        List<Grade> grades = activeOnly 
                ? gradeService.getActiveGrades() 
                : gradeService.getAllGrades();
        
        List<GradeResponse> response = grades.stream()
                .map(this::toResponse)
                .toList();
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<GradeResponse> getGradeById(@PathVariable UUID id) {
        Grade grade = gradeService.getGradeById(id);
        return ResponseEntity.ok(toResponse(grade));
    }
    
    @GetMapping("/level/{level}")
    public ResponseEntity<List<GradeResponse>> getGradesByLevel(
            @PathVariable String level
    ) {
        List<Grade> grades = gradeService.getGradesByLevel(level);
        
        List<GradeResponse> response = grades.stream()
                .map(this::toResponse)
                .toList();
        
        return ResponseEntity.ok(response);
    }
    
    private GradeResponse toResponse(Grade grade) {
        return GradeResponse.builder()
                .id(grade.getId())
                .code(grade.getCode())
                .name(grade.getName())
                .level(grade.getLevel())
                .isActive(grade.isActive())
                .displayOrder(grade.getDisplayOrder())
                .build();
    }
}