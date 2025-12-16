package com.mimhus.user_module.application.dto.tutor;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SearchStudentsQueryRequest {
    private List<String> subjects;
    private List<String> grades;
    private String city;
    private String district;
    private BigDecimal minRate;
    private BigDecimal maxRate;
    private Double minRating;
    private Boolean isFeatured;
    private Boolean isAvailable;
    private Boolean isVerified;
}