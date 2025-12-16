package com.mimhus.authentication.api.controller;

import com.mimhus.authentication.application.dto.*;
import com.mimhus.authentication.application.usecase.LoginUseCase;
import com.mimhus.authentication.application.usecase.*;
import com.mimhus.shared_kernel.domain.id.UserId;
import com.mimhus.shared_kernel.infrastructure.web.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthenticationController {

    private final RegisterUseCase registerUseCase;
    private final LoginUseCase loginUseCase;
    private final RefreshTokenUseCase refreshTokenUseCase;
    private final LogoutUseCase logoutUseCase;
    private final TokenValidationUseCase tokenValidationUseCase;

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        try {
            AuthResponse response = registerUseCase.execute(request);
            return ApiResponse.success("User registered successfully", response);
        } catch (IllegalArgumentException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PostMapping("/login")
    public ApiResponse<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        try {
            AuthResponse response = loginUseCase.execute(request);
            return ApiResponse.success("Login successful", response);
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PostMapping("/refresh")
    public ApiResponse<AuthResponse> refreshToken(@Valid @RequestBody RefreshTokenRequest request) {
        try {
            AuthResponse response = refreshTokenUseCase.execute(request);
            return ApiResponse.success("Token refreshed successfully", response);
        } catch (IllegalArgumentException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PostMapping("/logout")
    public ApiResponse<Void> logout(@AuthenticationPrincipal String userIdString) {
        try {
            UserId userId = new UserId(userIdString);
            logoutUseCase.execute(userId);
            return ApiResponse.success();
        } catch (Exception e) {
            return ApiResponse.error("Logout failed");
        }
    }

    @PostMapping("/validate")
    public ResponseEntity<ApiResponse<TokenValidationResponse>> validateToken(
            @RequestHeader(value = "Authorization", required = false) String authHeader) {

        TokenValidationResponse response = tokenValidationUseCase.validateToken(authHeader);

        if (!response.isValid()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error(response.getMessage()));
        }

        return ResponseEntity.ok(ApiResponse.success(response));
    }

}