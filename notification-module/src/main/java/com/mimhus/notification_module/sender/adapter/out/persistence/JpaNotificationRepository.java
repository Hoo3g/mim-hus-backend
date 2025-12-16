package com.mimhus.notification_module.sender.adapter.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface JpaNotificationRepository extends JpaRepository<NotificationEntity, String> {

    List<NotificationEntity> findByStatus(String status);

    @Query("""
        SELECT n FROM NotificationEntity n
        WHERE n.status = 'RETRYING'
          AND n.nextRetryTime <= CURRENT_TIMESTAMP
    """)
    List<NotificationEntity> findPendingRetries();
}