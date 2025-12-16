package com.mimhus.notification_module.sender.domain.model;

import com.mimhus.notification_module.sender.domain.enums.Channel;
import lombok.Getter;

import java.time.Instant;

@Getter
public class DeliveryResult {
    private final Channel channel;
    private final boolean success;
    private final String message;
    private final Instant timestamp;
    
    private DeliveryResult(Channel channel, boolean success, String message) {
        this.channel = channel;
        this.success = success;
        this.message = message;
        this.timestamp = Instant.now();
    }
    
    public static DeliveryResult success(Channel channel, String message) {
        return new DeliveryResult(channel, true, message);
    }
    
    public static DeliveryResult failure(Channel channel, String errorMessage) {
        return new DeliveryResult(channel, false, errorMessage);
    }

}