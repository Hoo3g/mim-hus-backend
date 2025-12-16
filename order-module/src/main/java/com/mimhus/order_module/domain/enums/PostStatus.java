package com.mimhus.order_module.domain.enums;

import lombok.Getter;

@Getter
public enum PostStatus {
    OPEN("Đang mở"),
    CLOSED("Đã đóng"),
    IN_PROGRESS("Đang tiến hành"),
    COMPLETED("Hoàn thành"),
    CANCELLED("Đã hủy"),
    MATCHED("Đã chọn");

    private final String description;

    PostStatus(String description) {
        this.description = description;
    }

    public boolean canAcceptApplications() {
        return this == OPEN;
    }

    public boolean canCreateOrder() {
        return this == OPEN;
    }
}
