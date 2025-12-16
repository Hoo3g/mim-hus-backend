package com.mimhus.authorization.api.controller;

import com.mimhus.authorization.application.dto.AuthorizationRequest;
import com.mimhus.authorization.application.dto.AuthorizationResponse;
import com.mimhus.authorization.application.usecase.authorization.CheckPermissionUseCase;
import com.mimhus.shared_kernel.infrastructure.web.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/authorization")
public class AuthorizationController {

    private final CheckPermissionUseCase checkPermissionUseCase;

    public AuthorizationController(CheckPermissionUseCase checkPermissionUseCase) {
        this.checkPermissionUseCase = checkPermissionUseCase;
    }

    @PostMapping("/check")
    public ResponseEntity<ApiResponse<AuthorizationResponse>> checkPermission(
            @RequestBody AuthorizationRequest request,
            @RequestHeader("Authorization") String bearerToken) {

        String token = bearerToken.replace("Bearer ", "");
        AuthorizationResponse allowed = checkPermissionUseCase.execute(request);
        return ResponseEntity.ok(ApiResponse.success(allowed));
    }
}
