package com.mimhus.authorization.infrastructure.mapper;

import com.mimhus.authorization.domain.model.entity.Role;
import com.mimhus.authorization.domain.model.id.RoleId;
import com.mimhus.authorization.infrastructure.entity.RoleEntity;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
public class RoleMapper {
    
    public Role toDomain(RoleEntity entity) {
        if (entity == null) {
            return null;
        }
        
        return Role.builder()
                .id(RoleId.of(entity.getId().toString()))
                .code(entity.getCode())
                .name(entity.getName())
                .meta(entity.getMeta())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }
    
    public RoleEntity toEntity(Role domain) {
        if (domain == null) {
            return null;
        }
        
        return RoleEntity.builder()
                .id(UUID.fromString(domain.getId().value()))
                .code(domain.getCode())
                .name(domain.getName())
                .meta(domain.getMeta())
                .createdAt(domain.getCreatedAt())
                .updatedAt(domain.getUpdatedAt())
                .build();
    }
    
    public List<Role> toDomainList(List<RoleEntity> entities) {
        if (entities == null) {
            return List.of();
        }
        
        return entities.stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }
    
    public List<RoleEntity> toEntityList(List<Role> domains) {
        if (domains == null) {
            return List.of();
        }
        
        return domains.stream()
                .map(this::toEntity)
                .collect(Collectors.toList());
    }
}