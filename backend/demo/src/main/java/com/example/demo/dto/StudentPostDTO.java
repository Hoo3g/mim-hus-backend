package com.example.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentPostDTO {
    private UUID id;
    private String title;
    private String description;
    private BigDecimal expectedSalary;
    private String status;
    private LocalDateTime createdAt;
    
    // Student info (nested)
    private StudentInfoDTO student;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StudentInfoDTO {
        private UUID id;
        private String fullName;
        private String avatarUrl;
        private String title;
    }
}
