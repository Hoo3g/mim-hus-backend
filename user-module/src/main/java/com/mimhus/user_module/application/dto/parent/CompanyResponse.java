package com.mimhus.user_module.application.dto.parent;

import com.mimhus.user_module.domain.model.Company;
import lombok.Builder;

import java.time.Instant;

@Builder
public record CompanyResponse(
        String userId,
        String fullName,
        String email,
        String phone,
        String avatarUrl,
        boolean isVerified,
        boolean isActive,
        boolean locked,
        Instant createdAt,
        Instant updatedAt,
        String address,
        String city,
        String district
) {
    public static CompanyResponse from(Company company) {
        return CompanyResponse.builder()
                .userId(company.getUserId().value())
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
}