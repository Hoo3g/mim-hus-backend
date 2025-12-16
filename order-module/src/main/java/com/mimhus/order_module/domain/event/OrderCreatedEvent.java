package com.mimhus.order_module.domain.event;

import com.mimhus.shared_kernel.domain.event.BaseDomainEvent;
import lombok.Getter;

import java.time.Instant;

@Getter
public class OrderCreatedEvent extends BaseDomainEvent {
    private final String posterId;
    private final String posterType;
    private final String orderType;
    private final String title;

    // Constructor for new event
    public OrderCreatedEvent(String orderId, String posterId,
                             String posterType, String orderType, String title) {
        super(orderId);
        this.posterId = posterId;
        this.posterType = posterType;
        this.orderType = orderType;
        this.title = title;
    }

    // Constructor for event reconstruction
    public OrderCreatedEvent(String eventId, Instant occurredOn, String orderId,
                             String posterId, String posterType, String orderType,
                             String title, int version) {
        super(eventId, occurredOn, orderId, version);
        this.posterId = posterId;
        this.posterType = posterType;
        this.orderType = orderType;
        this.title = title;
    }

}