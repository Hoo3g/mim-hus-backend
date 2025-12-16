package com.mimhus.authorization.application.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class PermissionResponse {
    private String id;
    private String roleId;
    private String resourceId;
    private String actionId;
}