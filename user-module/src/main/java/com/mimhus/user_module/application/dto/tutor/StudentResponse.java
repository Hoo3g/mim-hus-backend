// application/dto/response/StudentResponse.java (Updated)
package com.mimhus.user_module.application.dto.tutor;

import com.mimhus.user_module.application.dto.GradeResponse;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Data
@Builder
public class StudentResponse {
    private UUID userId;
    private String fullName;
    private String email;
    private String phone;
    private String avatarUrl;
    private String bio;
    private String city;
    private String district;
    private BigDecimal rating;
    private Integer totalReviews;
    private BigDecimal hourlyRateMin;
    private BigDecimal hourlyRateMax;
    private List<StudentSubjectResponse> subjects;
    private List<GradeResponse> grades;
}