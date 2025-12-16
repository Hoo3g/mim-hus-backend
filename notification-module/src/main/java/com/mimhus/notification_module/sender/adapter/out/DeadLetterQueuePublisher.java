package com.mimhus.notification_module.sender.adapter.out;

import com.mimhus.notification_module.sender.domain.model.Notification;
import com.mimhus.notification_module.sender.domain.enums.Channel;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.HashMap;
import java.util.Map;

@Component
public class DeadLetterQueuePublisher {
    private static final String DLQ_TOPIC = "notification.dead-letter";
    
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;
    
    public DeadLetterQueuePublisher(
            @Qualifier("senderKafkaTemplate") KafkaTemplate<String, String> kafkaTemplate,
                                   ObjectMapper objectMapper) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }
    
    public void sendToDeadLetter(Notification notification, Channel channel, String error) {
        try {
            Map<String, Object> dlqMessage = new HashMap<>();
            dlqMessage.put("notificationId", notification.getId().getValue());
            dlqMessage.put("recipientId", notification.getRecipientId());
            dlqMessage.put("channel", channel.getValue());
            dlqMessage.put("error", error);
            dlqMessage.put("attempts", notification.getRetryPolicy().getCurrentAttempt());
            dlqMessage.put("timestamp", System.currentTimeMillis());
            
            String message = objectMapper.writeValueAsString(dlqMessage);
            kafkaTemplate.send(DLQ_TOPIC, notification.getId().getValue(), message);
            
        } catch (Exception e) {
            System.err.println("Failed to send to DLQ: " + e.getMessage());
        }
    }
}