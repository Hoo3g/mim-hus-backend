package com.mimhus.order_module.adapter.out.event.dto;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

import java.time.Instant;

@Getter
public class ApplicationRejectedEventDto extends DomainEventDto {
    private final String applicationId;
    private final String applicantId;
    private final String rejecterId;
    private final String reason;

    @JsonCreator
    public ApplicationRejectedEventDto(
            @JsonProperty("eventId") String eventId,
            @JsonProperty("occurredOn") Instant occurredOn,
            @JsonProperty("aggregateId") String aggregateId,
            @JsonProperty("eventType") String eventType,
            @JsonProperty("version") int version,
            @JsonProperty("applicationId") String applicationId,
            @JsonProperty("applicantId") String applicantId,
            @JsonProperty("rejecterId") String rejecterId,
            @JsonProperty("reason") String reason) {
        super(eventId, occurredOn, aggregateId, eventType, version);
        this.applicationId = applicationId;
        this.applicantId = applicantId;
        this.rejecterId = rejecterId;
        this.reason = reason;
    }
}
