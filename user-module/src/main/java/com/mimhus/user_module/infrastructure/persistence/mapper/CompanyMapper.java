package com.mimhus.user_module.infrastructure.persistence.mapper;

import com.mimhus.shared_kernel.domain.id.UserId;
import com.mimhus.user_module.domain.model.Company;
import com.mimhus.user_module.infrastructure.persistence.entity.CompanyEntity;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
public class CompanyMapper {
    
    public CompanyEntity toEntity(Company company) {
        if (company == null) {
            return null;
        }
        
        return CompanyEntity.builder()
                .userId(UUID.fromString(company.getUserId().value()))
                .fullName(company.getFullName())
                .email(company.getEmail())
                .phone(company.getPhone())
                .avatarUrl(company.getAvatarUrl())
                .isVerified(company.isVerified())
                .isActive(company.isActive())
                .locked(company.isLocked())
                .createdAt(company.getCreatedAt())
                .updatedAt(company.getUpdatedAt())
                .address(company.getAddress())
                .city(company.getCity())
                .district(company.getDistrict())
                .build();
    }
    
    public Company toDomain(CompanyEntity entity) {
        if (entity == null) {
            return null;
        }
        
        return Company.builder()
                .userId(UserId.of(entity.getUserId().toString()))
                .fullName(entity.getFullName())
                .email(entity.getEmail())
                .phone(entity.getPhone())
                .avatarUrl(entity.getAvatarUrl())
                .isVerified(entity.isVerified())
                .isActive(entity.isActive())
                .locked(entity.isLocked())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .address(entity.getAddress())
                .city(entity.getCity())
                .district(entity.getDistrict())
                .build();
    }
    
    public List<Company> toDomainList(List<CompanyEntity> entities) {
        if (entities == null) {
            return new ArrayList<>();
        }
        return entities.stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }
}