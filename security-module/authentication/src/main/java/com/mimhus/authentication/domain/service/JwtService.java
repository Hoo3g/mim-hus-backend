package com.mimhus.authentication.domain.service;

import com.mimhus.authentication.domain.model.UserCredential;
import com.mimhus.shared_kernel.domain.id.UserId;

import java.util.Date;
import java.util.Map;

public interface JwtService {
    String generateAccessToken(UserId userId, String username, Map<String, Object> claims);
    String generateRefreshToken(UserId userId);
    UserId extractUserId(String token);
    String extractUsername(String token);
    boolean validateToken(String token);
    boolean isTokenExpired(String token);

    boolean isTokenValid(String token, UserCredential user);
    Date extractExpiration(String token);

}
