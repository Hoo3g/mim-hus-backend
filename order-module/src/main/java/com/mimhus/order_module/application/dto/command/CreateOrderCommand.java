package com.mimhus.order_module.application.dto.command;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Getter
@AllArgsConstructor
@NoArgsConstructor
public class CreateOrderCommand {
    private String posterId;
    private String posterType;
    private String posterName;
    private String orderType;
    private String title;
    private String description;
    private List<String> subjects;
    private String gradeLevel;
    private String location;
    private String schedule;
    private BigDecimal hourlyRate;
    private String contactInfo;
}