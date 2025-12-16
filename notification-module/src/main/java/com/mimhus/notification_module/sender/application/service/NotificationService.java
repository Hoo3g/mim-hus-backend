package com.mimhus.notification_module.sender.application.service;

import com.mimhus.notification_module.sender.adapter.out.*;
import com.mimhus.notification_module.sender.domain.model.Notification;
import com.mimhus.notification_module.sender.domain.enums.Channel;
import com.mimhus.notification_module.sender.domain.event.NotificationFailedEvent;
import com.mimhus.notification_module.sender.domain.event.NotificationSentEvent;
import com.mimhus.notification_module.sender.application.port.out.NotificationRepositoryPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    private final NotificationRepositoryPort repository;
    private final SmtpEmailSender emailSender;
    private final TwilioSmsSender smsSender;
    private final WebSocketNotifier webNotifier;
    private final KafkaEventPublisher eventPublisher;
    private final DeadLetterQueuePublisher dlqPublisher;

    public NotificationService(NotificationRepositoryPort repository,
                               SmtpEmailSender emailSender,
                               TwilioSmsSender smsSender,
                               WebSocketNotifier webNotifier,
                               KafkaEventPublisher eventPublisher,
                               DeadLetterQueuePublisher dlqPublisher) {
        this.repository = repository;
        this.emailSender = emailSender;
        this.smsSender = smsSender;
        this.webNotifier = webNotifier;
        this.eventPublisher = eventPublisher;
        this.dlqPublisher = dlqPublisher;
    }

    @Transactional
    public void sendNotification(Notification notification) {
        try {
            log.info("Saving notification: id={}, recipient={}",
                    notification.getId().getValue(),
                    notification.getRecipientId());

            repository.save(notification);

            for (Channel channel : notification.getChannels()) {
                sendViaChannel(notification, channel);
            }

            log.info("Notification processing completed: id={}, status={}",
                    notification.getId().getValue(),
                    notification.getStatus());

        } catch (Exception e) {
            log.error("Failed to send notification: id={}, error={}",
                    notification.getId().getValue(),
                    e.getMessage(), e);
            handleSendFailure(notification, e);
        }
    }

    private void sendViaChannel(Notification notification, Channel channel) {
        try {
            log.info("Sending via channel: {} for notification: {}",
                    channel, notification.getId().getValue());

            switch (channel) {
                case EMAIL -> {
                    if (notification.getRecipientEmail() == null) {
                        log.warn("Skipping EMAIL: no recipient email for notification: {}",
                                notification.getId().getValue());
                        return;
                    }

                    // Composer đã render sẵn subject, body, htmlBody
                    // Không cần render lại từ template
                    if (notification.getHtmlBody() != null && !notification.getHtmlBody().isBlank()) {
                        emailSender.sendHtml(
                                notification.getRecipientEmail(),
                                notification.getSubject(),
                                notification.getBody(),
                                notification.getHtmlBody()
                        );
                    } else {
                        emailSender.send(
                                notification.getRecipientEmail(),
                                notification.getSubject(),
                                notification.getBody()
                        );
                    }

                    notification.markAsSent(channel, "Email sent successfully");
                    publishSuccessEvent(notification, channel);
                    log.info("Email sent successfully to: {}", notification.getRecipientEmail());
                }

                case SMS -> {
                    if (notification.getRecipientPhone() == null) {
                        log.warn("Skipping SMS: no recipient phone for notification: {}",
                                notification.getId().getValue());
                        return;
                    }

                    smsSender.send(
                            notification.getRecipientPhone(),
                            notification.getBody()
                    );
                    notification.markAsSent(channel, "SMS sent successfully");
                    publishSuccessEvent(notification, channel);
                    log.info("SMS sent successfully to: {}", notification.getRecipientPhone());
                }

//                case WEB -> {
//                    if (notification.getRecipientId() == null) {
//                        log.warn("Skipping WEB: no recipient ID for notification: {}",
//                                notification.getId().getValue());
//                        return;
//                    }
//
//                    webNotifier.notify(
//                            notification.getRecipientId(),
//                            notification.getSubject(),
//                            notification.getBody()
//                    );
//                    notification.markAsSent(channel, "Web notification sent successfully");
//                    publishSuccessEvent(notification, channel);
//                    log.info("Web notification sent successfully to user: {}",
//                            notification.getRecipientId());
//                }
            }

            repository.update(notification);

        } catch (Exception e) {
            log.error("Failed to send via channel {}: notification={}, error={}",
                    channel, notification.getId().getValue(), e.getMessage(), e);

            notification.markAsFailed(channel, e.getMessage());
            repository.update(notification);
            publishFailureEvent(notification, channel, e.getMessage());

            if (!notification.needsRetry()) {
                log.warn("Max retries reached for notification: {}, channel: {}",
                        notification.getId().getValue(), channel);
                dlqPublisher.sendToDeadLetter(notification, channel, e.getMessage());
            }
        }
    }

    private void handleSendFailure(Notification notification, Exception e) {
        notification.getChannels().forEach(channel -> {
            notification.markAsFailed(channel, e.getMessage());
            publishFailureEvent(notification, channel, e.getMessage());
        });
        repository.update(notification);
    }

    private void publishSuccessEvent(Notification notification, Channel channel) {
        NotificationSentEvent event = new NotificationSentEvent(
                notification.getId().getValue(),
                notification.getRecipientId(),
                channel
        );
        eventPublisher.publishSent(event);
    }

    private void publishFailureEvent(Notification notification, Channel channel, String error) {
        NotificationFailedEvent event = new NotificationFailedEvent(
                notification.getId().getValue(),
                notification.getRecipientId(),
                channel,
                error
        );
        eventPublisher.publishFailed(event);
    }
}