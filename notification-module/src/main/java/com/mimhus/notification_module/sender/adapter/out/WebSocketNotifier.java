package com.mimhus.notification_module.sender.adapter.out;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;
import java.util.HashMap;
import java.util.Map;

@Component
public class WebSocketNotifier {
    private final SimpMessagingTemplate messagingTemplate;
    
    public WebSocketNotifier(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }
    
    public void notify(String userId, String subject, String body) {
        try {
            Map<String, String> notification = new HashMap<>();
            notification.put("subject", subject);
            notification.put("body", body);
            notification.put("timestamp", String.valueOf(System.currentTimeMillis()));
            
            messagingTemplate.convertAndSendToUser(
                userId,
                "/queue/notifications",
                notification
            );
            
        } catch (Exception e) {
            throw new RuntimeException("Failed to send web notification to: " + userId, e);
        }
    }
}