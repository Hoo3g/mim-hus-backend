package com.mimhus.notification_module.sender.application.port.out;

import com.mimhus.notification_module.sender.domain.model.Notification;
import com.mimhus.notification_module.sender.domain.enums.NotificationStatus;
import com.mimhus.notification_module.sender.domain.valueobjects.NotificationId;

import java.util.List;
import java.util.Optional;

public interface NotificationRepositoryPort {
    void save(Notification notification);
    Optional<Notification> findById(NotificationId id);
    List<Notification> findByStatus(NotificationStatus status);
    List<Notification> findPendingRetries();
    void update(Notification notification);
}