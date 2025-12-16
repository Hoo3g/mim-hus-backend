package com.mimhus.user_module.application.dto.tutor;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@AllArgsConstructor
@Getter
@NoArgsConstructor
@Builder
public class UpdateRatingRequest {
    private BigDecimal rating;
    private Integer totalReviews;
    private Integer totalStudents;
}