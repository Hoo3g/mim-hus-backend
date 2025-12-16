package com.mimhus.order_module.adapter.out.event.dto;

import com.mimhus.order_module.domain.event.ApplicationApprovedEvent;
import com.mimhus.order_module.domain.event.ApplicationRejectedEvent;
import com.mimhus.order_module.domain.event.ApplicationSubmittedEvent;
import com.mimhus.order_module.domain.event.OrderCreatedEvent;
import com.mimhus.order_module.domain.valueobjects.ApplicationId;
import com.mimhus.shared_kernel.domain.event.DomainEvent;
import com.mimhus.shared_kernel.domain.id.UserId;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class DomainEventMapper {
    
    public DomainEventDto toDto(DomainEvent domainEvent) {
        if (domainEvent instanceof OrderCreatedEvent event) {
            return new OrderCreatedEventDto(
                    event.getEventId(),
                    event.getOccurredOn(),
                    event.getAggregateId(),
                    event.eventType(),
                    event.getVersion(),
                    event.getPosterId(),
                    event.getPosterType(),
                    event.getOrderType(),
                    event.getTitle()
            );
        } else if (domainEvent instanceof ApplicationSubmittedEvent event) {
            return new ApplicationSubmittedEventDto(
                    event.getEventId(),
                    event.getOccurredOn(),
                    event.getAggregateId(),
                    event.eventType(),
                    event.getVersion(),
                    event.getApplicationId().toString(),
                    event.getApplicantId().value(),
                    event.getApplicantType()

            );
        } else if (domainEvent instanceof ApplicationApprovedEvent event) {
            return new ApplicationApprovedEventDto(
                event.getEventId(),
                event.getOccurredOn(),
                event.getAggregateId(),
                event.eventType(),
                event.getVersion(),
                event.getApplicationId(),
                event.getApplicantId(),
                event.getApproverId()
            );
        } else if (domainEvent instanceof ApplicationRejectedEvent event) {
            return new ApplicationRejectedEventDto(
                event.getEventId(),
                event.getOccurredOn(),
                event.getAggregateId(),
                event.eventType(),
                event.getVersion(),
                event.getApplicationId(),
                event.getApplicantId(),
                event.getRejecterId(),
                event.getReason()
            );
        }
        
        throw new IllegalArgumentException("Unknown event type: " + domainEvent.getClass());
    }
    
    public DomainEvent toDomain(DomainEventDto dto) {
        if (dto instanceof OrderCreatedEventDto eventDto) {
            return new OrderCreatedEvent(
                    eventDto.getEventId(),
                    eventDto.getOccurredOn(),
                    eventDto.getAggregateId(),
                    eventDto.getPosterId(),
                    eventDto.getPosterType(),
                    eventDto.getOrderType(),
                    eventDto.getTitle(),
                    eventDto.getVersion()

            );
        } else if (dto instanceof ApplicationSubmittedEventDto eventDto) {
            return new ApplicationSubmittedEvent(
                    eventDto.getEventId(),
                    eventDto.getOccurredOn(),
                    eventDto.getAggregateId(),
                    ApplicationId.of(UUID.fromString(eventDto.getApplicationId())),
                    UserId.of(eventDto.getApplicantId()),
                    eventDto.getApplicantType(),
                    eventDto.getVersion()
            );
        } else if (dto instanceof ApplicationApprovedEventDto eventDto) {
            return new ApplicationApprovedEvent(
                    eventDto.getEventId(),
                    eventDto.getOccurredOn(),
                    eventDto.getAggregateId(),
                    eventDto.getApplicationId(),
                    eventDto.getApplicantId(),
                    eventDto.getApproverId(),
                    eventDto.getVersion()
            );
        } else if (dto instanceof ApplicationRejectedEventDto eventDto) {
            return new ApplicationRejectedEvent(
                    eventDto.getEventId(),
                    eventDto.getOccurredOn(),
                    eventDto.getAggregateId(),
                    eventDto.getApplicationId(),
                    eventDto.getApplicantId(),
                    eventDto.getRejecterId(),
                    eventDto.getReason(),
                    eventDto.getVersion()
            );
        }
        
        throw new IllegalArgumentException("Unknown DTO type: " + dto.getClass());
    }
}