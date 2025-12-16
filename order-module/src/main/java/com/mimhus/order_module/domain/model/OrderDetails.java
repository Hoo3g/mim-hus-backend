package com.mimhus.order_module.domain.model;

import lombok.Getter;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

@Getter
public class OrderDetails {

    private final String title;
    private final String description;
    private final List<String> subjects;      // Môn học
    private final String gradeLevel;          // Lớp/Cấp độ
    private final String location;            // Địa điểm
    private final String schedule;            // Lịch học
    private final BigDecimal hourlyRate;      // Học phí/giờ
    private final String contactInfo;         // Thông tin liên hệ

    private OrderDetails(Builder builder) {
        this.title = builder.title;
        this.description = builder.description;
        this.subjects = List.copyOf(builder.subjects);
        this.gradeLevel = builder.gradeLevel;
        this.location = builder.location;
        this.schedule = builder.schedule;
        this.hourlyRate = builder.hourlyRate;
        this.contactInfo = builder.contactInfo;
        
        validate();
    }

    private void validate() {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Title is required");
        }
        if (subjects == null || subjects.isEmpty()) {
            throw new IllegalArgumentException("At least one subject is required");
        }
        if (hourlyRate != null && hourlyRate.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Hourly rate cannot be negative");
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof OrderDetails that)) return false;
        return Objects.equals(title, that.title) &&
               Objects.equals(description, that.description) &&
               Objects.equals(subjects, that.subjects) &&
               Objects.equals(gradeLevel, that.gradeLevel) &&
               Objects.equals(location, that.location) &&
               Objects.equals(schedule, that.schedule) &&
               Objects.equals(hourlyRate, that.hourlyRate);
    }

    @Override
    public int hashCode() {
        return Objects.hash(title, description, subjects, gradeLevel, 
                          location, schedule, hourlyRate);
    }

    // Builder Pattern
    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String title;
        private String description;
        private List<String> subjects;
        private String gradeLevel;
        private String location;
        private String schedule;
        private BigDecimal hourlyRate;
        private String contactInfo;

        public Builder title(String title) {
            this.title = title;
            return this;
        }

        public Builder description(String description) {
            this.description = description;
            return this;
        }

        public Builder subjects(List<String> subjects) {
            this.subjects = subjects;
            return this;
        }

        public Builder gradeLevel(String gradeLevel) {
            this.gradeLevel = gradeLevel;
            return this;
        }

        public Builder location(String location) {
            this.location = location;
            return this;
        }

        public Builder schedule(String schedule) {
            this.schedule = schedule;
            return this;
        }

        public Builder hourlyRate(BigDecimal hourlyRate) {
            this.hourlyRate = hourlyRate;
            return this;
        }

        public Builder contactInfo(String contactInfo) {
            this.contactInfo = contactInfo;
            return this;
        }

        public OrderDetails build() {
            return new OrderDetails(this);
        }
    }
}