package com.mimhus.order_module.application.dto.command;

import lombok.Getter;

@Getter
public class ApplyToOrderCommand {
    private final String orderId;
    private final String applicantId;
    private final String applicantType;
    private final String applicantName;
    private final String message;

    public ApplyToOrderCommand(String orderId, String applicantId,
                              String applicantType, String applicantName, String message) {
        this.orderId = orderId;
        this.applicantId = applicantId;
        this.applicantType = applicantType;
        this.applicantName = applicantName;
        this.message = message;
    }
}