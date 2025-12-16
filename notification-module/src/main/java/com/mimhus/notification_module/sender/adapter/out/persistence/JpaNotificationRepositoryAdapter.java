package com.mimhus.notification_module.sender.adapter.out.persistence;

import com.mimhus.notification_module.sender.domain.model.Notification;
import com.mimhus.notification_module.sender.domain.enums.NotificationStatus;
import com.mimhus.notification_module.sender.application.port.out.NotificationRepositoryPort;
import com.mimhus.notification_module.sender.domain.valueobjects.NotificationId;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public class JpaNotificationRepositoryAdapter implements NotificationRepositoryPort {

    private final JpaNotificationRepository jpaRepo;

    public JpaNotificationRepositoryAdapter(JpaNotificationRepository jpaRepo) {
        this.jpaRepo = jpaRepo;
    }

    @Override
    public void save(Notification notification) {
        jpaRepo.save(toEntity(notification));
    }

    @Override
    public Optional<Notification> findById(NotificationId id) {
        return jpaRepo.findById(id.getValue())
                .map(this::toDomain);
    }

    @Override
    public List<Notification> findByStatus(NotificationStatus status) {
        return jpaRepo.findByStatus(status.name())
                .stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public List<Notification> findPendingRetries() {
        return jpaRepo.findPendingRetries()
                .stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public void update(Notification notification) {
        jpaRepo.save(toEntity(notification));
    }

    private NotificationEntity toEntity(Notification notification) {
        NotificationEntity entity = new NotificationEntity();
        entity.setId(notification.getId().getValue());
        entity.setSubject(notification.getSubject());
        entity.setBody(notification.getBody());
        entity.setRecipientId(notification.getRecipientId());
        entity.setStatus(notification.getStatus().name());
        return entity;
    }

    private Notification toDomain(NotificationEntity entity) {
        return Notification.builder()
                .id(NotificationId.of(entity.getId()))
                .subject(entity.getSubject())
                .body(entity.getBody())
                .recipientId(entity.getRecipientId())
                .build();
    }
}
