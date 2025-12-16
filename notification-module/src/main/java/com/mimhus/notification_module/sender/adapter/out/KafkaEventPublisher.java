package com.mimhus.notification_module.sender.adapter.out;

import com.mimhus.notification_module.sender.domain.event.NotificationFailedEvent;
import com.mimhus.notification_module.sender.domain.event.NotificationSentEvent;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import com.fasterxml.jackson.databind.ObjectMapper;

@Component
public class KafkaEventPublisher {
    private static final String SENT_TOPIC = "notification.sent";
    private static final String FAILED_TOPIC = "notification.failed";
    
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;
    
    public KafkaEventPublisher(
            @Qualifier("senderKafkaTemplate") KafkaTemplate<String, String> kafkaTemplate,
                              ObjectMapper objectMapper) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }
    
    public void publishSent(NotificationSentEvent event) {
        try {
            String message = objectMapper.writeValueAsString(event);
            kafkaTemplate.send(SENT_TOPIC, event.getNotificationId(), message);
        } catch (Exception e) {
            System.err.println("Failed to publish sent event: " + e.getMessage());
        }
    }
    
    public void publishFailed(NotificationFailedEvent event) {
        try {
            String message = objectMapper.writeValueAsString(event);
            kafkaTemplate.send(FAILED_TOPIC, event.getNotificationId(), message);
        } catch (Exception e) {
            System.err.println("Failed to publish failed event: " + e.getMessage());
        }
    }
}
