package com.mimhus.user_module.infrastructure.persistence.mapper;

import com.mimhus.user_module.domain.model.Subject;
import com.mimhus.user_module.infrastructure.persistence.entity.SubjectEntity;
import org.springframework.stereotype.Component;

@Component
public class SubjectMapper {
    
    public Subject toDomain(SubjectEntity entity) {
        if (entity == null) return null;
        
        return Subject.builder()
                .id(entity.getId())
                .code(entity.getCode())
                .name(entity.getName())
                .description(entity.getDescription())
                .category(entity.getCategory())
                .isActive(entity.getIsActive())
                .displayOrder(entity.getDisplayOrder())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }
    
    public SubjectEntity toEntity(Subject domain) {
        if (domain == null) return null;
        
        return SubjectEntity.builder()
                .id(domain.getId())
                .code(domain.getCode())
                .name(domain.getName())
                .description(domain.getDescription())
                .category(domain.getCategory())
                .isActive(domain.isActive())
                .displayOrder(domain.getDisplayOrder())
                .createdAt(domain.getCreatedAt())
                .updatedAt(domain.getUpdatedAt())
                .build();
    }
}