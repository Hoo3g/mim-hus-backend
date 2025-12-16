package com.mimhus.notification_module.sender.adapter.in;

import com.mimhus.notification_module.sender.application.service.NotificationService;
import com.mimhus.notification_module.sender.domain.model.Notification;
import com.mimhus.notification_module.sender.domain.model.RetryPolicy;
import com.mimhus.notification_module.sender.domain.enums.Channel;
import com.mimhus.notification_module.sender.domain.valueobjects.NotificationId;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class KafkaNotificationListener {
    private final NotificationService notificationService;
    private final ObjectMapper objectMapper;
    
    public KafkaNotificationListener(NotificationService notificationService,
                                    ObjectMapper objectMapper) {
        this.notificationService = notificationService;
        this.objectMapper = objectMapper;
    }
    
    @KafkaListener(topics = "notification.requested", 
                   groupId = "notification-sender-group")
    public void handleNotificationRequest(String message) {
        try {
            Map<String, Object> data = objectMapper.readValue(message, Map.class);
            
            Notification notification = buildNotification(data);
            notificationService.sendNotification(notification);
            
        } catch (Exception e) {
            System.err.println("Error processing notification request: " + e.getMessage());
        }
    }
    
    private Notification buildNotification(Map<String, Object> data) {
        String subject = (String) data.get("subject");
        String body = (String) data.get("bodyText");
        String htmlBody = (String) data.get("bodyHtml");
        String eventType = (String) data.get("eventType");

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> recipients = 
            (List<Map<String, Object>>) data.get("recipients");
        
        @SuppressWarnings("unchecked")
        List<String> channelStrings = (List<String>) data.get("channels");
        
        List<Channel> channels = channelStrings.stream()
            .map(Channel::fromString)
            .collect(Collectors.toList());
        
        // Tạo notification cho recipient đầu tiên (hoặc loop qua tất cả)
        Map<String, Object> recipient = recipients.getFirst();

        return Notification.builder()
                .id(NotificationId.generate())
                .subject(subject)
                .body(body)
                .htmlBody(htmlBody)
                .recipientId((String) recipient.get("userId"))
                .recipientEmail((String) recipient.get("email"))
                .recipientPhone((String) recipient.get("phoneNumber"))
                .channels(channels)
                .retryPolicy(RetryPolicy.defaultPolicy())
                .build();
    }
}
