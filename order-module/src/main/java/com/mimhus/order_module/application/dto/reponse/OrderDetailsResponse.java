package com.mimhus.order_module.application.dto.reponse;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class OrderDetailsResponse {
    private String orderId;
    private PosterInfo poster;
    private String orderType;
    private String title;
    private String description;
    private List<String> subjects;
    private String gradeLevel;
    private String location;
    private String schedule;
    private BigDecimal hourlyRate;
    private String status;
    private List<ApplicationInfo> applications;
    private String createdAt;
}