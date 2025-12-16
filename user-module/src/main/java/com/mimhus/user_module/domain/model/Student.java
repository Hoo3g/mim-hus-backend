package com.mimhus.user_module.domain.model;

import lombok.Builder;
import lombok.Getter;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Getter
@ToString(callSuper = true)
@SuperBuilder
public class Student extends User {

    private final UUID entityId;  // ID from students table

    private final LocalDate dateOfBirth;
    private final String gender;
    private final String address;
    private final String city;
    private final String district;
    private final String bio;

    private final String educationLevel;
    private final String university;
    private final String major;
    private final Integer graduationYear;
    private final Integer teachingExperience;

    @Builder.Default
    private final BigDecimal hourlyRateMin = BigDecimal.ZERO;
    @Builder.Default
    private final BigDecimal hourlyRateMax = BigDecimal.ZERO;

    @Builder.Default
    private final BigDecimal rating = BigDecimal.ZERO;

    @Builder.Default
    private final Integer totalReviews = 0;

    @Builder.Default
    private final Integer totalStudents = 0;

    @Builder.Default
    private final boolean isFeatured = false;

    @Builder.Default
    private final boolean isAvailable = true;

    private final List<StudentSubject> subjects;
    private final List<Grade> grades;

    // Domain behaviors
    public boolean canAcceptBooking() {
        return isActive && isAvailable && !locked;
    }

    public boolean hasSubject(UUID subjectId) {
        return subjects != null && subjects.stream()
                .anyMatch(ts -> ts.getSubject().getId().equals(subjectId));
    }

    public boolean hasGrade(UUID gradeId) {
        return grades != null && grades.stream()
                .anyMatch(g -> g.getId().equals(gradeId));
    }
}