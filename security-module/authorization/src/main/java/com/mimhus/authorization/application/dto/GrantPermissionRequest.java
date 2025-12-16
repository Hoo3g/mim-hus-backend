package com.mimhus.authorization.application.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class GrantPermissionRequest {
    @NotNull(message = "Role ID is required")
    private String roleId;
    
    @NotNull(message = "Resource ID is required")
    private String resourceId;
    
    @NotNull(message = "Action ID is required")
    private String actionId;
}