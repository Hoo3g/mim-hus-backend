package com.mimhus.authentication.infrastructure.messaging;

import com.mimhus.shared_kernel.domain.event.UserRegisteredEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class KafkaUserEventPublisher {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    private static final String TOPIC = "user-registered-events";

    public KafkaUserEventPublisher(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publish(UserRegisteredEvent event) {
        kafkaTemplate.send(TOPIC, event.getUserId(), event);
    }
}
