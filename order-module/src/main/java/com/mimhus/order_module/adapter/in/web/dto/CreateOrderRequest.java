package com.mimhus.order_module.adapter.in.web.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

@Setter
@Getter
public class CreateOrderRequest {
    @NotBlank(message = "Poster type is required")
    private String posterType;
    
    @NotBlank(message = "Poster name is required")
    private String posterName;
    
    @NotBlank(message = "Order type is required")
    private String orderType;
    
    @NotBlank(message = "Title is required")
    @Size(max = 200, message = "Title must not exceed 200 characters")
    private String title;
    
    @Size(max = 2000, message = "Description must not exceed 2000 characters")
    private String description;
    
    @NotEmpty(message = "At least one subject is required")
    private List<String> subjects;
    
    private String gradeLevel;
    private String location;
    private String schedule;
    
    @DecimalMin(value = "0.0", inclusive = false, message = "Hourly rate must be positive")
    private BigDecimal hourlyRate;
    
    private String contactInfo;

}
