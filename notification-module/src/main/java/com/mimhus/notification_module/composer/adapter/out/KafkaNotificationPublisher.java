package com.mimhus.notification_module.composer.adapter.out;

import com.mimhus.notification_module.composer.domain.event.NotificationComposedEvent;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import com.fasterxml.jackson.databind.ObjectMapper;

@Component
public class KafkaNotificationPublisher {
    private static final String NOTIFICATION_TOPIC = "notification.requested";

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public KafkaNotificationPublisher(
            @Qualifier("composerKafkaTemplate") KafkaTemplate<String, String> kafkaTemplate,
            ObjectMapper objectMapper) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    public void publish(NotificationComposedEvent event) {
        try {
            String message = objectMapper.writeValueAsString(event);
            kafkaTemplate.send(NOTIFICATION_TOPIC, event.getEventId(), message);
        } catch (Exception e) {
            throw new RuntimeException("Failed to publish notification event", e);
        }
    }
}
