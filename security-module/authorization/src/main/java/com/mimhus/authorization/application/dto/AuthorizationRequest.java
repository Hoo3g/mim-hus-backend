package com.mimhus.authorization.application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Request gửi từ API Gateway -> Authorization Service
 * để kiểm tra quyền truy cập của người dùng (RBAC)
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthorizationRequest {
    /** ID người dùng (UUID hoặc String) */
    private String userId;

    /** Danh sách role mà user đang có (ví dụ: ["ROLE_ADMIN", "ROLE_USER"]) */
    private List<String> roles;

    /** Tên tài nguyên (vd: "user", "order", "product") */
    private String resource;

    /** Hành động cần kiểm tra (vd: "GET", "POST", "PUT", "DELETE") */
    private String method;
}