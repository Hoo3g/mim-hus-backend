package com.mimhus.order_module.adapter.out.event.dto;

import java.util.Map;

public record ApplicationRejectedMessage(
        String applicationId,
        String applicantId,
        String reason,
        Map<String, String> variables
) {}