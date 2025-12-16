package com.mimhus.authorization.application.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class AssignRolesRequest {
    @NotNull(message = "User ID is required")
    private String userId;
    
    @NotEmpty(message = "Role IDs cannot be empty")
    private List<String> roleIds;
}