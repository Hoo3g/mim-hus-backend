package com.mimhus.notification_module.sender.application.service;

import com.mimhus.notification_module.sender.domain.model.Notification;
import com.mimhus.notification_module.sender.domain.enums.NotificationStatus;
import com.mimhus.notification_module.sender.application.port.out.NotificationRepositoryPort;
import com.mimhus.notification_module.sender.domain.valueobjects.NotificationId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class NotificationStatusUpdater {
    private final NotificationRepositoryPort repository;
    
    public NotificationStatusUpdater(NotificationRepositoryPort repository) {
        this.repository = repository;
    }
    
    @Transactional
    public void updateStatus(NotificationId id, NotificationStatus newStatus) {
        Notification notification = repository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Notification not found: " + id));
        
        // Status update logic (nếu cần custom logic)
        repository.update(notification);
    }
    
    public NotificationStatus getStatus(NotificationId id) {
        return repository.findById(id)
            .map(Notification::getStatus)
            .orElseThrow(() -> new IllegalArgumentException("Notification not found: " + id));
    }
}