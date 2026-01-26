package com.example.demo.service;

import com.example.demo.dto.CompanyProfileDTO;
import com.example.demo.entity.CompanyProfile;
import com.example.demo.repository.CompanyProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CompanyProfileService {
    
    private final CompanyProfileRepository companyProfileRepository;
    
    public List<CompanyProfileDTO> getAllCompanies() {
        return companyProfileRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public CompanyProfileDTO getCompanyById(UUID id) {
        CompanyProfile company = companyProfileRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Company not found with id: " + id));
        return convertToDTO(company);
    }
    
    private CompanyProfileDTO convertToDTO(CompanyProfile company) {
        return CompanyProfileDTO.builder()
                .id(company.getId())
                .companyName(company.getCompanyName())
                .logoUrl(company.getLogoUrl())
                .description(company.getDescription())
                .website(company.getWebsite())
                .location(company.getLocation())
                .createdAt(company.getCreatedAt())
                .build();
    }
}
