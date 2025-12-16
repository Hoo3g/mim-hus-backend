package com.mimhus.order_module.adapter.out.event.dto;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

import java.time.Instant;

@Getter
public class OrderCreatedEventDto extends DomainEventDto {
    private final String posterId;
    private final String posterType;
    private final String orderType;
    private final String title;
    
    @JsonCreator
    public OrderCreatedEventDto(
            @JsonProperty("eventId") String eventId,
            @JsonProperty("occurredOn") Instant occurredOn,
            @JsonProperty("aggregateId") String aggregateId,
            @JsonProperty("eventType") String eventType,
            @JsonProperty("version") int version,
            @JsonProperty("posterId") String posterId,
            @JsonProperty("posterType") String posterType,
            @JsonProperty("orderType") String orderType,
            @JsonProperty("title") String title) {
        super(eventId, occurredOn, aggregateId, eventType, version);
        this.posterId = posterId;
        this.posterType = posterType;
        this.orderType = orderType;
        this.title = title;
    }
}

