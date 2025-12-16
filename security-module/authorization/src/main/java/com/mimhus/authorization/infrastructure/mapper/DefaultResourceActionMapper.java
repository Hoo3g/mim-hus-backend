package com.mimhus.authorization.infrastructure.mapper;

import com.mimhus.authorization.domain.service.ResourceActionMapper;
import jakarta.servlet.http.HttpServletRequest;

import java.util.Map;
import java.util.Optional;
import java.util.Set;

public class DefaultResourceActionMapper implements ResourceActionMapper {

    private static final Map<String, String> HTTP_METHOD_TO_ACTION = Map.of(
        "GET", "READ",
        "POST", "CREATE",
        "PUT", "UPDATE",
        "PATCH", "UPDATE",
        "DELETE", "DELETE"
    );

    // Các endpoint public không cần check permission
    private static final Set<String> PUBLIC_ENDPOINTS = Set.of(
        "/api/auth/login",
        "/api/auth/register",
        "/api/public"
    );

    @Override
    public boolean shouldCheckPermission(HttpServletRequest request) {
        String uri = request.getRequestURI();
        
        // Skip public endpoints
        return PUBLIC_ENDPOINTS.stream()
            .noneMatch(uri::startsWith);
    }

    @Override
    public Optional<String> extractActionCode(HttpServletRequest request) {
        String method = request.getMethod().toUpperCase();
        return Optional.ofNullable(HTTP_METHOD_TO_ACTION.get(method));
    }

    @Override
    public Optional<String> extractResourceCode(HttpServletRequest request) {
        String uri = request.getRequestURI();  // ví dụ: /api/v1/users/123
        String[] parts = uri.replaceFirst("^/api/v\\d+/", "").split("/");

        if (parts.length == 0 || parts[0].isBlank()) {
            return Optional.empty();
        }

        // Tạo code kiểu USER_API thay vì USERS
        String resourceCode = parts[0].toUpperCase() + "_API";
        return Optional.of(resourceCode);
    }

}