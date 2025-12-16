package com.mimhus.notification_module.composer.domain.event;

import com.mimhus.notification_module.composer.domain.model.Recipient;
import lombok.Getter;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Getter
public class NotificationComposedEvent {
    private final String eventId;
    private final String subject;
    private final String bodyText;
    private final String bodyHtml;
    private final List<Recipient> recipients;
    private final List<String> channels;
    private final Instant createdAt;

    public NotificationComposedEvent(String subject, String bodyHtml,
                                     List<Recipient> recipients,
                                     List<String> channels) {
        this(subject, bodyHtml, bodyHtml, recipients, channels);
    }

    public NotificationComposedEvent(String subject,
                                     String bodyText,
                                     String bodyHtml,
                                     List<Recipient> recipients,
                                     List<String> channels) {
        this.eventId = UUID.randomUUID().toString();
        this.subject = subject;
        this.bodyText = bodyText;
        this.bodyHtml = bodyHtml;
        this.recipients = recipients;
        this.channels = channels;
        this.createdAt = Instant.now();
    }
}