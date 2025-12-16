package com.mimhus.authorization.infrastructure.messaging;

import com.mimhus.authorization.application.listener.UserRegisteredEventHandler;
import com.mimhus.shared_kernel.domain.event.UserRegisteredEvent;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

@Component
public class KafkaUserRegisteredListener {

    private final UserRegisteredEventHandler handler;

    public KafkaUserRegisteredListener(UserRegisteredEventHandler handler) {
        this.handler = handler;
    }

    @KafkaListener(topics = "user-registered-events", groupId = "authorization-service")
    public void onUserRegistered(@Payload UserRegisteredEvent event) {
        handler.handle(event);
    }
}
