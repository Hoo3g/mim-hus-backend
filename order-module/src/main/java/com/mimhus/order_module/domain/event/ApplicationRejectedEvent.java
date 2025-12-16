package com.mimhus.order_module.domain.event;

import com.mimhus.shared_kernel.domain.event.BaseDomainEvent;
import lombok.Getter;

import java.time.Instant;

@Getter
public class ApplicationRejectedEvent extends BaseDomainEvent {
    private final String applicationId;
    private final String applicantId;
    private final String rejecterId;
    private final String reason;
    
    public ApplicationRejectedEvent(String orderId, String applicationId,
                                   String applicantId, String rejecterId, String reason) {
        super(orderId);
        this.applicationId = applicationId;
        this.applicantId = applicantId;
        this.rejecterId = rejecterId;
        this.reason = reason;
    }
    
    public ApplicationRejectedEvent(String eventId, Instant occurredOn,
                                   String orderId, String applicationId,
                                   String applicantId, String rejecterId, 
                                   String reason, int version) {
        super(eventId, occurredOn, orderId, version);
        this.applicationId = applicationId;
        this.applicantId = applicantId;
        this.rejecterId = rejecterId;
        this.reason = reason;
    }

}