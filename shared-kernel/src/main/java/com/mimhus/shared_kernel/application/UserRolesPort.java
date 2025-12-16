package com.mimhus.shared_kernel.application;

import com.mimhus.shared_kernel.domain.id.UserId;

import java.util.List;

public interface UserRolesPort {

    /**
     * Lấy danh sách role của user.
     * @param userId id của user
     * @return danh sách role code (ví dụ: ["ADMIN", "USER"])
     */
    List<String> getUserRoles(UserId userId);

    /**
     * Lấy danh sách permission của user (nếu cần).
     * Có thể để trống hoặc return List.of() nếu Authentication chưa dùng đến.
     */
    List<String> getUserPermissions(UserId userId);

    /**
     * Kiểm tra user có role cụ thể không.
     */
    boolean hasRole(UserId userId, String role);

    /**
     * Kiểm tra user có permission cụ thể không.
     */
    boolean hasPermission(UserId userId, String permission);
}