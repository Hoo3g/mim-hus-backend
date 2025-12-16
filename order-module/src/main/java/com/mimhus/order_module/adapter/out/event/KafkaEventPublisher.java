package com.mimhus.order_module.adapter.out.event;

import com.mimhus.order_module.adapter.out.event.dto.ApplicationApprovedMessage;
import com.mimhus.order_module.adapter.out.event.dto.ApplicationRejectedMessage;
import com.mimhus.order_module.adapter.out.event.dto.ApplicationSubmittedMessage;
import com.mimhus.order_module.adapter.out.event.dto.OrderCreatedMessage;
import com.mimhus.order_module.application.port.out.NotificationPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class KafkaEventPublisher implements NotificationPort {

    private static final Logger log = LoggerFactory.getLogger(KafkaEventPublisher.class);

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public KafkaEventPublisher(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    @Override
    public void notifyOrderCreated(String posterId, String posterName, Map<String, String> variables) {
        try {
            OrderCreatedMessage message = new OrderCreatedMessage(
                    variables.get("orderId"),
                    posterId,
                    posterName,
                    variables
            );

            kafkaTemplate.send("order-created-events", posterId, message);
            log.info("Sent OrderCreatedMessage for posterId={} to topic=order-created-events", posterId);
        } catch (Exception e) {
            log.error("Failed to send OrderCreatedMessage: {}", e.getMessage(), e);
        }
    }

    @Override
    public void notifyApplicationSubmitted(String applicationId, String orderId, String applicantId, Map<String, String> variables) {
        try {
            ApplicationSubmittedMessage message = new ApplicationSubmittedMessage(
                    applicationId,
                    orderId,
                    applicantId,
                    variables
            );

            kafkaTemplate.send("application-submitted-events", applicantId, message);
            log.info("Sent ApplicationSubmittedMessage for applicantId={} to topic=application-submitted-events", applicantId);
        } catch (Exception e) {
            log.error("Failed to send ApplicationSubmittedMessage: {}", e.getMessage(), e);
        }
    }

    @Override
    public void notifyApplicationApproved(String applicationId, String applicantId, Map<String, String> variables) {
        try {
            ApplicationApprovedMessage message = new ApplicationApprovedMessage(
                    applicationId,
                    applicantId,
                    variables
            );

            kafkaTemplate.send("application-approved-events", applicantId, message);
            log.info("Sent ApplicationApprovedMessage for applicantId={} to topic=application-approved-events", applicantId);
        } catch (Exception e) {
            log.error("Failed to send ApplicationApprovedMessage: {}", e.getMessage(), e);
        }
    }

    @Override
    public void notifyApplicationRejected(String applicationId, String applicantId, String reason, Map<String, String> variables) {
        try {
            ApplicationRejectedMessage message = new ApplicationRejectedMessage(
                    applicationId,
                    applicantId,
                    reason,
                    variables
            );

            kafkaTemplate.send("application-rejected-events", applicantId, message);
            log.info("Sent ApplicationRejectedMessage for applicantId={} to topic=application-rejected-events", applicantId);
        } catch (Exception e) {
            log.error("Failed to send ApplicationRejectedMessage: {}", e.getMessage(), e);
        }
    }
}
