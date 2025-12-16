package com.mimhus.user_module.application.usecase.parent;

import com.mimhus.shared_kernel.domain.id.UserId;
import com.mimhus.user_module.domain.service.CompanyService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DeleteCompanyUseCase {
    
    private final CompanyService companyService;
    
    @Transactional
    public void execute(String companyId) {
        companyService.deleteCompany(UserId.of(companyId));
    }
}