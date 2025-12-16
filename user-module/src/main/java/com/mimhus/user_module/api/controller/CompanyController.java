package com.mimhus.user_module.api.controller;

import com.mimhus.shared_kernel.infrastructure.web.ApiResponse;
import com.mimhus.user_module.application.dto.UpdateAddressRequest;
import com.mimhus.user_module.application.dto.parent.CreateCompanyRequest;
import com.mimhus.user_module.application.dto.parent.CompanyResponse;
import com.mimhus.user_module.application.dto.parent.SearchCompanysQueryRequest;
import com.mimhus.user_module.application.dto.parent.UpdateCompanyRequest;
import com.mimhus.user_module.application.usecase.company.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/v1/companys")
@RequiredArgsConstructor
public class CompanyController {
    
    private final CreateCompanyUseCase createCompanyUseCase;
    private final UpdateCompanyUseCase updateCompanyUseCase;
    private final GetCompanyUseCase getCompanyUseCase;
    private final DeleteCompanyUseCase deleteCompanyUseCase;
    private final SearchCompanysUseCase searchCompanysUseCase;
    private final VerifyCompanyUseCase verifyCompanyUseCase;
    private final LockCompanyUseCase lockCompanyUseCase;
    private final UpdateCompanyAddressUseCase updateCompanyAddressUseCase;
    
    @PostMapping
    public ResponseEntity<ApiResponse<CompanyResponse>> createCompany(
            @Valid @RequestBody CreateCompanyRequest request) {
        
        CompanyResponse response = createCompanyUseCase.execute(request);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
    
    @PutMapping("/{companyId}")
    public ResponseEntity<ApiResponse<CompanyResponse>> updateCompany(
            @PathVariable String companyId,
            @Valid @RequestBody UpdateCompanyRequest request) {
        
        CompanyResponse response = updateCompanyUseCase.execute(request);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
    
    @GetMapping("/{companyId}")
    public ResponseEntity<ApiResponse<CompanyResponse>> getCompany(@PathVariable String companyId) {
        CompanyResponse response = getCompanyUseCase.execute(companyId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
    
    @DeleteMapping("/{companyId}")
    public ResponseEntity<ApiResponse<Void>> deleteCompany(@PathVariable String companyId) {
        deleteCompanyUseCase.execute(companyId);
        return ResponseEntity.ok(ApiResponse.success());
    }
    
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<CompanyResponse>>> searchCompanys(
            @RequestBody SearchCompanysQueryRequest request) {
        
        List<CompanyResponse> response = searchCompanysUseCase.execute(request);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
    
    @PatchMapping("/{companyId}/verify")
    public ResponseEntity<ApiResponse<CompanyResponse>> verifyCompany(@PathVariable String companyId) {
        CompanyResponse response = verifyCompanyUseCase.execute(companyId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
    
    @PatchMapping("/{companyId}/lock")
    public ResponseEntity<ApiResponse<CompanyResponse>> lockCompany(@PathVariable String companyId) {
        CompanyResponse response = lockCompanyUseCase.execute(companyId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
    
    @PatchMapping("/{companyId}/address")
    public ResponseEntity<ApiResponse<CompanyResponse>> updateAddress(
            @Valid @RequestBody UpdateAddressRequest request) {
        
        CompanyResponse response = updateCompanyAddressUseCase.execute(request);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}