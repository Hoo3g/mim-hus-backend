package com.mimhus.notification_module.sender.domain.event;

import com.mimhus.notification_module.sender.domain.enums.Channel;
import lombok.Getter;

import java.time.Instant;

@Getter
public class NotificationFailedEvent {
    private final String notificationId;
    private final String recipientId;
    private final Channel channel;
    private final String errorMessage;
    private final Instant failedAt;
    
    public NotificationFailedEvent(String notificationId, String recipientId,
                                  Channel channel, String errorMessage) {
        this.notificationId = notificationId;
        this.recipientId = recipientId;
        this.channel = channel;
        this.errorMessage = errorMessage;
        this.failedAt = Instant.now();
    }

}