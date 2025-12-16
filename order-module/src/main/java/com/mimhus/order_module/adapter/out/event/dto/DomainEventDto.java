package com.mimhus.order_module.adapter.out.event.dto;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import lombok.Getter;

import java.time.Instant;

@Getter
@JsonTypeInfo(use = JsonTypeInfo.Id.CLASS, property = "@type")
public abstract class DomainEventDto {
    private final String eventId;
    private final Instant occurredOn;
    private final String aggregateId;
    private final String eventType;
    private final int version;
    
    @JsonCreator
    protected DomainEventDto(
            @JsonProperty("eventId") String eventId,
            @JsonProperty("occurredOn") Instant occurredOn,
            @JsonProperty("aggregateId") String aggregateId,
            @JsonProperty("eventType") String eventType,
            @JsonProperty("version") int version) {
        this.eventId = eventId;
        this.occurredOn = occurredOn;
        this.aggregateId = aggregateId;
        this.eventType = eventType;
        this.version = version;
    }

}
