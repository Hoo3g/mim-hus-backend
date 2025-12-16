package com.mimhus.order_module.adapter.out.event.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.Map;

@Data
@AllArgsConstructor
public class NotificationMessage {
    private String posterId;
    private String eventType;
    private Map<String, String> variables;
}