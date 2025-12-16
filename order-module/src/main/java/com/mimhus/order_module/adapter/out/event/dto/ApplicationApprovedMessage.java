package com.mimhus.order_module.adapter.out.event.dto;

import java.util.Map;

public record ApplicationApprovedMessage(
        String applicationId,
        String applicantId,
        Map<String, String> variables
) {}