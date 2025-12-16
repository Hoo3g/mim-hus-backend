package com.mimhus.notification_module.sender.application.service;

import com.mimhus.notification_module.sender.domain.model.Notification;
import com.mimhus.notification_module.sender.application.port.out.NotificationRepositoryPort;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class RetryScheduler {
    private final NotificationRepositoryPort repository;
    private final NotificationService notificationService;
    
    public RetryScheduler(NotificationRepositoryPort repository,
                          NotificationService notificationService) {
        this.repository = repository;
        this.notificationService = notificationService;
    }
    
    @Scheduled(fixedDelay = 60000) // Chạy mỗi phút
    public void retryFailedNotifications() {
        List<Notification> pendingRetries = repository.findPendingRetries();
        
        for (Notification notification : pendingRetries) {
            if (notification.needsRetry()) {
                try {
                    notificationService.sendNotification(notification);
                } catch (Exception e) {
                    System.err.println("Retry failed for notification: " + 
                                     notification.getId().getValue());
                }
            }
        }
    }
}