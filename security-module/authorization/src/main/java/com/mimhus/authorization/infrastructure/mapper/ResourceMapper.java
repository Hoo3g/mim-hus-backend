package com.mimhus.authorization.infrastructure.mapper;

import com.mimhus.authorization.domain.model.entity.Resource;
import com.mimhus.authorization.domain.model.id.ResourceId;
import com.mimhus.authorization.infrastructure.entity.ResourceEntity;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
public class ResourceMapper {
    
    public Resource toDomain(ResourceEntity entity) {
        if (entity == null) {
            return null;
        }
        
        return Resource.builder()
                .id(ResourceId.of(entity.getId().toString()))
                .code(entity.getCode())
                .name(entity.getName())
                .meta(entity.getMeta())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }
    
    public ResourceEntity toEntity(Resource domain) {
        if (domain == null) {
            return null;
        }
        
        return ResourceEntity.builder()
                .id(UUID.fromString(domain.getId().value()))
                .code(domain.getCode())
                .name(domain.getName())
                .meta(domain.getMeta())
                .createdAt(domain.getCreatedAt())
                .updatedAt(domain.getUpdatedAt())
                .build();
    }
    
    public List<Resource> toDomainList(List<ResourceEntity> entities) {
        if (entities == null) {
            return List.of();
        }
        
        return entities.stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }
    
    public List<ResourceEntity> toEntityList(List<Resource> domains) {
        if (domains == null) {
            return List.of();
        }
        
        return domains.stream()
                .map(this::toEntity)
                .collect(Collectors.toList());
    }
}