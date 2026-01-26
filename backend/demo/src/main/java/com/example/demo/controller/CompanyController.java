package com.example.demo.controller;

import com.example.demo.dto.CompanyProfileDTO;
import com.example.demo.service.CompanyProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/companies")
@RequiredArgsConstructor
public class CompanyController {

    private final CompanyProfileService companyProfileService;

    @GetMapping
    public List<CompanyProfileDTO> getAllCompanies() {
        return companyProfileService.getAllCompanies();
    }

    @GetMapping("/{id}")
    public CompanyProfileDTO getCompanyById(@PathVariable UUID id) {
        return companyProfileService.getCompanyById(id);
    }
}
