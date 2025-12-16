package com.mimhus.authorization.domain.service;

import jakarta.servlet.http.HttpServletRequest;

import java.util.Optional;

public interface ResourceActionMapper {
    Optional<String> extractResourceCode(HttpServletRequest request);
    Optional<String> extractActionCode(HttpServletRequest request);
    boolean shouldCheckPermission(HttpServletRequest request);
}