package com.mimhus.authentication.application.usecase;

import com.mimhus.authentication.application.dto.TokenValidationResponse;

public interface TokenValidationUseCase {
    TokenValidationResponse validateToken(String authHeader);
}
