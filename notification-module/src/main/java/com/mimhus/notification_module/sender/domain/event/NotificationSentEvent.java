package com.mimhus.notification_module.sender.domain.event;

import com.mimhus.notification_module.sender.domain.enums.Channel;
import lombok.Getter;

import java.time.Instant;

@Getter
public class NotificationSentEvent {
    private final String notificationId;
    private final String recipientId;
    private final Channel channel;
    private final Instant sentAt;
    
    public NotificationSentEvent(String notificationId, String recipientId, 
                                Channel channel) {
        this.notificationId = notificationId;
        this.recipientId = recipientId;
        this.channel = channel;
        this.sentAt = Instant.now();
    }

}