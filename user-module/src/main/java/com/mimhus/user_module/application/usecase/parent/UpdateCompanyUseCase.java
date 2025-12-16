package com.mimhus.user_module.application.usecase.parent;

import com.mimhus.shared_kernel.domain.id.UserId;
import com.mimhus.user_module.application.dto.parent.CompanyResponse;
import com.mimhus.user_module.application.dto.parent.UpdateCompanyRequest;
import com.mimhus.user_module.domain.model.Company;
import com.mimhus.user_module.domain.service.CompanyService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class UpdateCompanyUseCase {
    
    private final CompanyService companyService;
    
    @Transactional
    public CompanyResponse execute(UpdateCompanyRequest command) {
        Company existingCompany = companyService.getCompanyById(UserId.of(command.getUserId()))
                .orElseThrow(() -> new IllegalStateException("Company not found"));
        
        Company updatedCompany = Company.builder()
                .userId(existingCompany.getUserId())
                .fullName(command.getFullName())
                .email(command.getEmail())
                .phone(command.getPhone())
                .avatarUrl(command.getAvatarUrl())
                .isVerified(existingCompany.isVerified())
                .isActive(existingCompany.isActive())
                .locked(existingCompany.isLocked())
                .createdAt(existingCompany.getCreatedAt())
                .updatedAt(Instant.now())
                .address(command.getAddress())
                .city(command.getCity())
                .district(command.getDistrict())
                .build();
        
        Company result = companyService.updateCompany(updatedCompany);
        return CompanyResponse.from(result);
    }
    

}