package com.mimhus.notification_module.composer.enums;

import lombok.Getter;

@Getter
public enum PolicyType {
    CLASS_POSTED("class.posted"),
    OTP_REQUESTED("otp.requested"),
    ENROLLMENT_CONFIRMED("enrollment.confirmed"),
    PAYMENT_RECEIVED("payment.received"),
    CLASS_REMINDER("class.reminder"),
    ORDER_CREATED("order.created"),
    APPLICATION_SUBMITTED("application.submitted"),
    APPLICATION_APPROVED("application.approved"),
    APPLICATION_REJECTED("application.rejected");

    private final String eventType;
    
    PolicyType(String eventType) {
        this.eventType = eventType;
    }

    public static PolicyType fromEventType(String eventType) {
        for (PolicyType type : values()) {
            if (type.getEventType().equals(eventType)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown event type: " + eventType);
    }
}