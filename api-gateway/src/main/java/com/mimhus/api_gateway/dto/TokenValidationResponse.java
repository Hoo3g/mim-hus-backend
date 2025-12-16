package com.mimhus.api_gateway.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TokenValidationResponse {
    private boolean valid;
    private String userId;
    private String username;
    private String email;
    private List<String> roles;
    private Long expiresAt;

    public static TokenValidationResponse invalid(String reason) {
        return TokenValidationResponse.builder()
                .valid(false)
                .build();
    }
}