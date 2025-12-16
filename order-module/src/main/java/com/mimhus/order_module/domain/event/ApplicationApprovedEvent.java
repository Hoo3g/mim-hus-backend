package com.mimhus.order_module.domain.event;

import com.mimhus.shared_kernel.domain.event.BaseDomainEvent;
import lombok.Getter;

import java.time.Instant;

@Getter
public class ApplicationApprovedEvent extends BaseDomainEvent {
    private final String applicationId;
    private final String applicantId;
    private final String approverId;

    public ApplicationApprovedEvent(String orderId, String applicationId,
                                    String applicantId, String approverId) {
        super(orderId);
        this.applicationId = applicationId;
        this.applicantId = applicantId;
        this.approverId = approverId;
    }

    public ApplicationApprovedEvent(String eventId, Instant occurredOn,
                                    String orderId, String applicationId,
                                    String applicantId, String approverId, int version) {
        super(eventId, occurredOn, orderId, version);
        this.applicationId = applicationId;
        this.applicantId = applicantId;
        this.approverId = approverId;
    }

}