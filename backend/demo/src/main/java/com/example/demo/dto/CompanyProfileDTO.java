package com.example.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CompanyProfileDTO {
    private UUID id;
    private String companyName;
    private String logoUrl;
    private String description;
    private String website;
    private String location;
    private LocalDateTime createdAt;
}
