package com.mimhus.notification_module.sender.domain.model;

import com.mimhus.notification_module.composer.enums.PolicyType;
import com.mimhus.notification_module.sender.domain.enums.Channel;
import com.mimhus.notification_module.sender.domain.enums.NotificationStatus;
import com.mimhus.notification_module.sender.domain.valueobjects.NotificationId;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.*;

@Getter
@Setter
public class Notification {
    private final NotificationId id;
    private final String subject;
    private final String body;
    private final String recipientId;
    private final String recipientEmail;
    private final String recipientPhone;
    private final List<Channel> channels;
    private NotificationStatus status;
    private final RetryPolicy retryPolicy;
    private final List<DeliveryResult> deliveryResults;
    private String htmlBody;
    private final PolicyType policyType;
    private final Map<String, String> variables;
    private final Instant createdAt;
    private Instant updatedAt;
    
    private Notification(Builder builder) {
        this.id = Objects.requireNonNull(builder.id, "Notification ID cannot be null");
        this.subject = Objects.requireNonNull(builder.subject, "Subject cannot be null");
        this.body = Objects.requireNonNull(builder.textBody, "Body cannot be null");
        this.recipientId = Objects.requireNonNull(builder.recipientId, "Recipient ID cannot be null");
        this.recipientEmail = builder.recipientEmail;
        this.recipientPhone = builder.recipientPhone;
        this.channels = new ArrayList<>(builder.channels);
        this.policyType = builder.policyType;
        this.variables = builder.variables != null ? new HashMap<>(builder.variables) : new HashMap<>();
        this.status = NotificationStatus.PENDING;
        this.retryPolicy = builder.retryPolicy != null ? builder.retryPolicy : RetryPolicy.defaultPolicy();
        this.deliveryResults = new ArrayList<>();
        this.createdAt = Instant.now();
        this.updatedAt = Instant.now();
    }
    
    public void markAsSent(Channel channel, String message) {
        DeliveryResult result = DeliveryResult.success(channel, message);
        deliveryResults.add(result);
        
        if (allChannelsDelivered()) {
            this.status = NotificationStatus.SENT;
        }
        this.updatedAt = Instant.now();
    }
    
    public void markAsFailed(Channel channel, String errorMessage) {
        DeliveryResult result = DeliveryResult.failure(channel, errorMessage);
        deliveryResults.add(result);
        
        if (retryPolicy.canRetry()) {
            this.status = NotificationStatus.RETRYING;
            retryPolicy.incrementAttempt();
        } else {
            this.status = NotificationStatus.FAILED;
        }
        this.updatedAt = Instant.now();
    }
    
    public boolean needsRetry() {
        return status == NotificationStatus.RETRYING && 
               retryPolicy.isTimeForRetry() &&
               retryPolicy.canRetry();
    }
    
    private boolean allChannelsDelivered() {
        long successCount = deliveryResults.stream()
            .filter(DeliveryResult::isSuccess)
            .count();
        return successCount >= channels.size();
    }

    public boolean hasHtmlBody() {
        return htmlBody != null && !htmlBody.isEmpty();
    }


    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private NotificationId id;
        private String subject;
        private String textBody;
        private String recipientId;
        private String recipientEmail;
        private String recipientPhone;
        private List<Channel> channels = new ArrayList<>();
        @Getter
        private String htmlBody;
        private Map<String, String> variables;
        private PolicyType policyType;
        private RetryPolicy retryPolicy;

        public Builder id(NotificationId id) {
            this.id = id;
            return this;
        }

        public Builder subject(String subject) {
            this.subject = subject;
            return this;
        }

        public Builder body(String body) {
            this.textBody = body;
            return this;
        }

        public Builder recipientId(String recipientId) {
            this.recipientId = recipientId;
            return this;
        }

        public Builder recipientEmail(String recipientEmail) {
            this.recipientEmail = recipientEmail;
            return this;
        }

        public Builder recipientPhone(String recipientPhone) {
            this.recipientPhone = recipientPhone;
            return this;
        }

        public Builder channels(List<Channel> channels) {
            this.channels = channels;
            return this;
        }

        public Builder addChannel(Channel channel) {
            this.channels.add(channel);
            return this;
        }

        public Builder retryPolicy(RetryPolicy retryPolicy) {
            this.retryPolicy = retryPolicy;
            return this;
        }

        public Builder htmlBody(String htmlBody) {
            this.htmlBody = htmlBody;
            return this;
        }

        public Builder policyType(PolicyType policyType) {
            this.policyType = policyType;
            return this;
        }

        public Builder variables(Map<String, String> variables) {
            this.variables = variables;
            return this;
        }

        public Notification build() {
            return new Notification(this);
        }

    }
}
