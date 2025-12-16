package com.mimhus.notification_module.sender.domain.enums;

public enum NotificationStatus {
    PENDING,    // Chờ gửi
    SENT,       // Đã gửi thành công
    FAILED,     // Thất bại hoàn toàn
    RETRYING    // Đang retry
}
