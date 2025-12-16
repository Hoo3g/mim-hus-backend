package com.mimhus.authorization.application.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CheckPermissionRequest {
    @NotNull(message = "User ID is required")
    private String userId;
    
    @NotNull(message = "Resource ID is required")
    private String resourceId;
    
    @NotNull(message = "Action ID is required")
    private String actionId;
}