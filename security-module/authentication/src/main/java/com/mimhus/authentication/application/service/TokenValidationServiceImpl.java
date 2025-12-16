package com.mimhus.authentication.application.service;

import com.mimhus.authentication.application.dto.TokenValidationResponse;
import com.mimhus.authentication.application.usecase.TokenValidationUseCase;
import com.mimhus.authentication.domain.model.UserCredential;
import com.mimhus.authentication.domain.repository.UserCredentialRepository;
import com.mimhus.authentication.domain.service.JwtService;
import com.mimhus.shared_kernel.application.UserRolesPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class TokenValidationServiceImpl implements TokenValidationUseCase {

    private final JwtService jwtService;
    private final UserCredentialRepository userCredentialRepository;
    private final UserRolesPort userRolesPort;

    @Override
    public TokenValidationResponse validateToken(String authHeader) {
        try {
            // Kiểm tra header hợp lệ
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                log.warn("Missing or invalid Authorization header");
                return invalidResponse("Invalid token format");
            }

            String token = authHeader.substring(7);

            String username = jwtService.extractUsername(token);
            if (username == null) {
                log.warn("Token does not contain username");
                return invalidResponse("Invalid token");
            }

            UserCredential user = userCredentialRepository.findByUsername(username)
                    .orElse(null);
            if (user == null) {
                log.warn("User not found: {}", username);
                return invalidResponse("User not found");
            }

            if (!jwtService.isTokenValid(token, user)) {
                log.warn("Token expired or invalid for user: {}", username);
                return invalidResponse("Token expired or invalid");
            }

            List<String> roles = userRolesPort.getUserRoles(user.getId());

            long expiresAt = jwtService.extractExpiration(token).getTime();

            return new TokenValidationResponse(
                    true,
                    user.getId().toString(),
                    user.getUsername(),
                    user.getEmail(),
                    roles,
                    expiresAt,
                    "Token validated successfully"
            );

        } catch (Exception e) {
            log.error("Error validating token: {}", e.getMessage(), e);
            return invalidResponse("Token validation failed");
        }
    }

    private TokenValidationResponse invalidResponse(String message) {
        return new TokenValidationResponse(false, null, null, null, List.of(), null, message);
    }
}
