package com.mimhus.authorization.application.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class AddRoleToUsersRequest {
    @NotEmpty(message = "User IDs cannot be empty")
    private List<String> userIds;
    
    @NotNull(message = "Role ID is required")
    private String roleId;
}
