package com.mimhus.user_module.application.usecase.parent;

import com.mimhus.shared_kernel.domain.id.UserId;
import com.mimhus.user_module.application.dto.UpdateAddressRequest;
import com.mimhus.user_module.application.dto.parent.CompanyResponse;
import com.mimhus.user_module.domain.model.Company;
import com.mimhus.user_module.domain.service.CompanyService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UpdateCompanyAddressUseCase {
    
    private final CompanyService companyService;
    
    @Transactional
    public CompanyResponse execute(UpdateAddressRequest command) {
        Company company = companyService.updateAddress(
                UserId.of(command.getCompanyId()),
                command.getAddress(),
                command.getCity(),
                command.getDistrict()
        );
        
        return CompanyResponse.from(company);
    }

}