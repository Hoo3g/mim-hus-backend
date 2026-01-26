package com.example.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobPostingDTO {
    private UUID id;
    private String title;
    private String description;
    private String jobCategory;
    private String jobType;
    private String workMode;
    private BigDecimal salary;
    private String location;
    private List<String> requirements;
    private List<String> benefits;
    private String status;
    private LocalDateTime postedDate;
    
    // Company info (nested)
    private CompanyInfoDTO company;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CompanyInfoDTO {
        private UUID id;
        private String companyName;
        private String logoUrl;
        private String location;
    }
}
