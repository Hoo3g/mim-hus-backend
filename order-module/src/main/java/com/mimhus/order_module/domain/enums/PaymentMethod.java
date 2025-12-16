package com.mimhus.order_module.domain.enums;

import lombok.Getter;

@Getter
public enum PaymentMethod {
    VNPAY("VNPay"),
    PAYOS("PayOS"),
    CASH("Tiền mặt"),
    BANK_TRANSFER("Chuyển khoản");

    private final String description;

    PaymentMethod(String description) {
        this.description = description;
    }

    public boolean isOnlinePayment() {
        return this == VNPAY || this == PAYOS;
    }
}
