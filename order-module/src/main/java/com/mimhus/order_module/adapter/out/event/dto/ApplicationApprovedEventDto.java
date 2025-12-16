package com.mimhus.order_module.adapter.out.event.dto;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

import java.time.Instant;

@Getter
public class ApplicationApprovedEventDto extends DomainEventDto{
    private final String applicationId;
    private final String applicantId;
    private final String approverId;

    @JsonCreator
    public ApplicationApprovedEventDto(
            @JsonProperty("eventId") String eventId,
            @JsonProperty("occurredOn") Instant occurredOn,
            @JsonProperty("aggregateId") String aggregateId,
            @JsonProperty("eventType") String eventType,
            @JsonProperty("version") int version,
            @JsonProperty("applicationId") String applicationId,
            @JsonProperty("applicantId") String applicantId,
            @JsonProperty("approverId") String approverId) {

        super(eventId, occurredOn, aggregateId, eventType, version);
        this.applicationId = applicationId;
        this.applicantId = applicantId;
        this.approverId = approverId;
    }
}
