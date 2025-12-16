package com.mimhus.notification_module.composer.adapter.in;

import com.fasterxml.jackson.core.type.TypeReference;
import com.mimhus.notification_module.composer.adapter.out.KafkaNotificationPublisher;
import com.mimhus.notification_module.composer.application.service.NotificationComposerService;
import com.mimhus.notification_module.composer.domain.event.NotificationComposedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;

@Component
public class KafkaEventListener {

    private static final Logger log = LoggerFactory.getLogger(KafkaEventListener.class);

    private final NotificationComposerService composerService;
    private final KafkaNotificationPublisher publisher;
    private final ObjectMapper objectMapper;

    public KafkaEventListener(NotificationComposerService composerService,
                              KafkaNotificationPublisher publisher,
                              ObjectMapper objectMapper) {
        this.composerService = composerService;
        this.publisher = publisher;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(
            topics = {
                    "order-created-events",
                    "application-submitted-events",
                    "application-approved-events",
                    "application-rejected-events"
            },
            groupId = "notification-composer-group",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void handleOrderEvents(
            @Payload String message,
            @Header(KafkaHeaders.RECEIVED_TOPIC) String topic) {

        try {
            log.info("Received event from topic: {}", topic);
            log.debug("Message content: {}", message);

            // Parse message
            Map<String, Object> eventData = objectMapper.readValue(
                    message,
                    new TypeReference<Map<String, Object>>() {}
            );

            // Xác định eventType dựa trên topic
            String eventType = mapTopicToEventType(topic);
            eventData.put("eventType", eventType);

            log.info("Processing event type: {}", eventType);

            // Compose notification
            NotificationComposedEvent composedEvent =
                    composerService.composeNotification(eventType, eventData);

            log.info("Notification composed: subject={}, recipients={}",
                    composedEvent.getSubject(),
                    composedEvent.getRecipients().size());

            // Publish sang Sender
            publisher.publish(composedEvent);

            log.info("Notification published to sender");

        } catch (Exception e) {
            log.error("Error processing event from topic {}: {}", topic, e.getMessage(), e);
            // TODO: Gửi sang Dead Letter Queue nếu cần
        }
    }

    @KafkaListener(
            topics = {"otp.requested", "enrollment.confirmed", "class.posted"},
            groupId = "notification-composer-group",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void handleOtherEvents(
            @Payload String message,
            @Header(KafkaHeaders.RECEIVED_TOPIC) String topic) {

        try {
            Map<String, Object> eventData = objectMapper.readValue(
                    message,
                    new TypeReference<Map<String, Object>>() {}
            );
            String eventType = (String) eventData.get("eventType");

            if (eventType == null) {
                eventType = topic; // Fallback to topic name
                eventData.put("eventType", eventType);
            }

            log.info("Processing event type: {}", eventType);

            NotificationComposedEvent composedEvent =
                    composerService.composeNotification(eventType, eventData);

            publisher.publish(composedEvent);

            log.info("Notification sent for: {}", eventType);

        } catch (Exception e) {
            log.error("Error processing event from topic {}: {}", topic, e.getMessage(), e);
        }
    }

    /**
     * Map Kafka topic → EventType cho Notification Policy
     */
    private String mapTopicToEventType(String topic) {
        return switch (topic) {
            case "order-created-events" -> "order.created";
            case "application-submitted-events" -> "application.submitted";
            case "application-approved-events" -> "application.approved";
            case "application-rejected-events" -> "application.rejected";
            default -> topic; // Fallback
        };
    }
}