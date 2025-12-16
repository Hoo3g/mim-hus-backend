// infrastructure/persistence/mapper/GradeMapper.java
package com.mimhus.user_module.infrastructure.persistence.mapper;

import com.mimhus.user_module.domain.model.Grade;
import com.mimhus.user_module.infrastructure.persistence.entity.GradeEntity;
import org.springframework.stereotype.Component;

@Component
public class GradeMapper {
    
    public Grade toDomain(GradeEntity entity) {
        if (entity == null) return null;
        
        return Grade.builder()
                .id(entity.getId())
                .code(entity.getCode())
                .name(entity.getName())
                .level(entity.getLevel())
                .isActive(entity.getIsActive())
                .displayOrder(entity.getDisplayOrder())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }
    
    public GradeEntity toEntity(Grade domain) {
        if (domain == null) return null;
        
        return GradeEntity.builder()
                .id(domain.getId())
                .code(domain.getCode())
                .name(domain.getName())
                .level(domain.getLevel())
                .isActive(domain.isActive())
                .displayOrder(domain.getDisplayOrder())
                .createdAt(domain.getCreatedAt())
                .updatedAt(domain.getUpdatedAt())
                .build();
    }
}