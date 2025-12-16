package com.mimhus.user_module.application.usecase.parent;

import com.mimhus.user_module.application.dto.parent.CompanyResponse;
import com.mimhus.user_module.application.dto.parent.SearchCompanysQueryRequest;
import com.mimhus.user_module.domain.model.Company;
import com.mimhus.user_module.domain.service.CompanyService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SearchCompanysUseCase {

    private final CompanyService companyService;

    @Transactional(readOnly = true)
    public List<CompanyResponse> execute(SearchCompanysQueryRequest query) {
        List<Company> companys = companyService.searchCompanys(
                query.getCity(),
                query.getDistrict(),
                query.getIsVerified(),
                query.getIsActive(),
                query.getIsLocked()
        );

        return companys.stream()
                .map(CompanyResponse::from)
                .collect(Collectors.toList());
    }
}