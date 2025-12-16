package com.mimhus.order_module.adapter.in.web.dto;

import lombok.Getter;

import java.time.Instant;

@Getter
public class ErrorResponse {
    private final int status;
    private final String message;
    private final Instant timestamp;

    public ErrorResponse(int status, String message, Instant timestamp) {
        this.status = status;
        this.message = message;
        this.timestamp = timestamp;
    }
}