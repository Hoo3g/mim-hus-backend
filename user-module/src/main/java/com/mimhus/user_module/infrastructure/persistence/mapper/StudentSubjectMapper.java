package com.mimhus.user_module.infrastructure.persistence.mapper;

import com.mimhus.user_module.domain.model.ProficiencyLevel;
import com.mimhus.user_module.domain.model.Subject;
import com.mimhus.user_module.domain.model.StudentSubject;
import com.mimhus.user_module.infrastructure.persistence.entity.SubjectEntity;
import com.mimhus.user_module.infrastructure.persistence.entity.StudentSubjectEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class StudentSubjectMapper {
    
    private final SubjectMapper subjectMapper; // Assuming you have this
    
    /**
     * Map StudentSubjectEntity to StudentSubject domain
     */
    public StudentSubject toDomain(StudentSubjectEntity entity, SubjectEntity subjectEntity) {
        if (entity == null) return null;
        
        // Assuming Subject is fetched from SubjectEntity or master data
        Subject subject = subjectMapper.toDomain(subjectEntity);
        
        return StudentSubject.builder()
                .subject(subject)
                .proficiencyLevel(ProficiencyLevel.valueOf(entity.getProficiencyLevel()))
                .yearsOfExperience(entity.getYearsOfExperience())
                .build();
    }
    
    /**
     * Map StudentSubject domain to StudentSubjectEntity
     */
    public StudentSubjectEntity toEntity(StudentSubject domain, UUID studentId) {
        if (domain == null) return null;
        
        return StudentSubjectEntity.builder()
                .studentId(studentId)
                .subjectId(domain.getSubject().getId())
                .proficiencyLevel(String.valueOf(domain.getProficiencyLevel()))
                .yearsOfExperience(domain.getYearsOfExperience())
                .build();
    }
    
    /**
     * Update existing entity from domain
     */
    public void updateEntity(StudentSubject domain, StudentSubjectEntity entity) {
        if (domain == null || entity == null) return;
        
        entity.setProficiencyLevel(String.valueOf(domain.getProficiencyLevel()));
        entity.setYearsOfExperience(domain.getYearsOfExperience());
    }
    
    /**
     * Map list of domain objects to entity list
     */
    public List<StudentSubjectEntity> toEntityList(List<StudentSubject> domains, UUID studentId) {
        if (domains == null) return List.of();
        
        return domains.stream()
                .map(domain -> toEntity(domain, studentId))
                .collect(Collectors.toList());
    }
}