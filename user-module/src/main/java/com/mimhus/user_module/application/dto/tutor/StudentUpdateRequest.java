// domain/repository/StudentUpdateRequest.java
package com.mimhus.user_module.application.dto.tutor;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@Builder
public class StudentUpdateRequest {
    private String bio;
    private String address;
    private String city;
    private String district;
    private String phone;
    
    private String educationLevel;
    private String university;
    private String major;
    private Integer graduationYear;
    private Integer teachingExperience;
    
    private BigDecimal hourlyRateMin;
    private BigDecimal hourlyRateMax;
    
    private Boolean isAvailable;
    
    // Only fields that are non-null will be updated
    public boolean hasProfileUpdate() {
        return bio != null || address != null || city != null || district != null;
    }
    
    public boolean hasEducationUpdate() {
        return educationLevel != null || university != null || 
               major != null || graduationYear != null;
    }
    
    public boolean hasRateUpdate() {
        return hourlyRateMin != null || hourlyRateMax != null;
    }
}