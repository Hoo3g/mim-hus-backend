package com.mimhus.order_module.domain.event;

import com.mimhus.order_module.domain.valueobjects.ApplicationId;
import com.mimhus.shared_kernel.domain.event.BaseDomainEvent;
import com.mimhus.shared_kernel.domain.id.UserId;
import lombok.Getter;

import java.time.Instant;

@Getter
public class ApplicationSubmittedEvent extends BaseDomainEvent {
    private final ApplicationId applicationId;
    private final UserId applicantId;
    private final String applicantType;
    
    public ApplicationSubmittedEvent(ApplicationId applicationId,
                                     String orderId,
                                     UserId applicantId, String applicantType) {
        super(orderId);
        this.applicationId = applicationId;
        this.applicantId = applicantId;
        this.applicantType = applicantType;
    }

    public ApplicationSubmittedEvent(String eventId, Instant occurredOn,
                                     String orderId, ApplicationId applicationId,
                                     UserId applicantId, String applicantType, int version) {
        super(eventId, occurredOn, orderId, version);
        this.applicationId = applicationId;
        this.applicantId = applicantId;
        this.applicantType = applicantType;
    }

}