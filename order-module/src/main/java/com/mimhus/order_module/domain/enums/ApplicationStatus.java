package com.mimhus.order_module.domain.enums;

import lombok.Getter;

@Getter
public enum ApplicationStatus {
    PENDING,      // Đang chờ duyệt
    APPROVED,     // Đã được chấp nhận
    REJECTED,     // Đã bị từ chối
    WITHDRAWN     // Người apply đã rút lại
}
