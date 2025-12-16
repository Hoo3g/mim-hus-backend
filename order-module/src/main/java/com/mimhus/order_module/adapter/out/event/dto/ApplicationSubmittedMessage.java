package com.mimhus.order_module.adapter.out.event.dto;

import java.util.Map;

public record ApplicationSubmittedMessage(
        String applicationId,
        String orderId,
        String applicantId,
        Map<String, String> variables
) {}