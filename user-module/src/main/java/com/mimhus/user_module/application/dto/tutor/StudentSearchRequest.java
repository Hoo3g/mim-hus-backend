// application/dto/request/StudentSearchRequest.java
package com.mimhus.user_module.application.dto.tutor;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Data
public class StudentSearchRequest {
    private List<UUID> subjectIds;
    private List<UUID> gradeIds;
    private String subjectName;
    private String gradeName;
    private String city;
    private String district;
    private BigDecimal minHourlyRate;
    private BigDecimal maxHourlyRate;
    private BigDecimal minRating;
    private Integer minExperience;
    private Boolean isFeatured;
    private Boolean isAvailable;
    private Boolean isVerified;
    private Boolean isActive;
}