// application/dto/request/AddGradeRequest.java
package com.mimhus.user_module.application.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.UUID;

@Data
public class AddGradeRequest {
    
    @NotNull(message = "Grade ID is required")
    private UUID gradeId;
}