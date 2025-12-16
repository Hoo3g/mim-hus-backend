package com.mimhus.api_gateway.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AuthorizationRequest {
    private String userId;
    private List<String> roles;
    private String resource;
    private String method;
}