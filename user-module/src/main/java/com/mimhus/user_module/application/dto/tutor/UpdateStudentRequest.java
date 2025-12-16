package com.mimhus.user_module.application.dto.tutor;

import com.mimhus.user_module.domain.model.Grade;
import com.mimhus.user_module.domain.model.Subject;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UpdateStudentRequest {
    private String userId;
    private String fullName;
    private String email;
    private String phone;
    private String avatarUrl;
    private LocalDate dateOfBirth;
    private String gender;
    private String address;
    private String city;
    private String district;
    private String bio;
    private String educationLevel;
    private String university;
    private String major;
    private Integer graduationYear;
    private Integer teachingExperience;
    private BigDecimal hourlyRateMin;
    private BigDecimal hourlyRateMax;
    private List<Subject> subjects;
    private List<Grade> grades;
}