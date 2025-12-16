package com.mimhus.authorization.application.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AuthorizationResponse {
    private boolean authorized;
    private String reason;
    private List<String> requiredPermissions;
}