package com.mimhus.order_module.domain.enums;

import lombok.Getter;

@Getter
public enum OrderStatus {
    OPEN,        // Đang mở, nhận applications
    CLOSED,      // Đã đóng (đã chọn được người)
    CANCELLED
}
