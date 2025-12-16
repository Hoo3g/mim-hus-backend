package com.mimhus.order_module.adapter.out.event.dto;

import java.util.Map;

public record OrderCreatedMessage(
        String orderId,
        String posterId,
        String posterName,
        Map<String, String> variables
) {}