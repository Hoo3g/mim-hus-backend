package com.mimhus.order_module.domain.enums;

import lombok.Getter;

@Getter
public enum PaymentStatus {
    PENDING("Chờ thanh toán"),
    PAID("Đã thanh toán"),
    FAILED("Thất bại"),
    REFUNDED("Đã hoàn tiền");

    private final String description;

    PaymentStatus(String description) {
        this.description = description;
    }

    public boolean isPaid() {
        return this == PAID;
    }

    public boolean canRefund() {
        return this == PAID;
    }
}
