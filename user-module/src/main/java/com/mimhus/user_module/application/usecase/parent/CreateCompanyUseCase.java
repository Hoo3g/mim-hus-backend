package com.mimhus.user_module.application.usecase.parent;

import com.mimhus.shared_kernel.domain.id.UserId;
import com.mimhus.user_module.application.dto.parent.CompanyResponse;
import com.mimhus.user_module.application.dto.parent.CreateCompanyRequest;
import com.mimhus.user_module.domain.model.Company;
import com.mimhus.user_module.domain.service.CompanyService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class CreateCompanyUseCase {
    
    private final CompanyService companyService;
    
    @Transactional
    public CompanyResponse execute(CreateCompanyRequest command) {
        Company company = Company.builder()
                .userId(UserId.of(command.getUserId()))
                .fullName(command.getFullName())
                .email(command.getEmail())
                .phone(command.getPhone())
                .avatarUrl(command.getAvatarUrl())
                .isVerified(false)
                .isActive(true)
                .locked(false)
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .address(command.getAddress())
                .city(command.getCity())
                .district(command.getDistrict())
                .build();
        
        Company createdCompany = companyService.createCompany(company);
        return CompanyResponse.from(createdCompany);
    }
}