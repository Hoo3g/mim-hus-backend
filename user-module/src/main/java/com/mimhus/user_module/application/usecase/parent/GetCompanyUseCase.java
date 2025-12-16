package com.mimhus.user_module.application.usecase.parent;

import com.mimhus.shared_kernel.domain.id.UserId;
import com.mimhus.user_module.application.dto.parent.CompanyResponse;
import com.mimhus.user_module.domain.model.Company;
import com.mimhus.user_module.domain.service.CompanyService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class GetCompanyUseCase {
    
    private final CompanyService companyService;
    
    @Transactional(readOnly = true)
    public CompanyResponse execute(String userId) {
        Company company = companyService.getCompanyById(UserId.of(userId))
                .orElseThrow(() -> new IllegalStateException("Company not found with id: " + userId));
        
        return CompanyResponse.from(company);
    }
}