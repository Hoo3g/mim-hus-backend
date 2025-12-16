package com.mimhus.shared_kernel.domain.event;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public abstract class BaseDomainEvent implements DomainEvent {
    private final String eventId;
    private final Instant occurredOn;
    private final String aggregateId;
    private final int version;
    
    protected BaseDomainEvent(String aggregateId) {
        this(aggregateId, 1);
    }
    
    protected BaseDomainEvent(String aggregateId, int version) {
        this.eventId = UUID.randomUUID().toString();
        this.occurredOn = Instant.now();
        this.aggregateId = aggregateId;
        this.version = version;
    }
    
    // Constructor for event reconstruction (from event store)
    protected BaseDomainEvent(String eventId, Instant occurredOn, 
                             String aggregateId, int version) {
        this.eventId = eventId;
        this.occurredOn = occurredOn;
        this.aggregateId = aggregateId;
        this.version = version;
    }
    
    @Override
    public String getEventId() {
        return eventId;
    }
    
    @Override
    public Instant getOccurredOn() {
        return occurredOn;
    }
    
    @Override
    public String getAggregateId() {
        return aggregateId;
    }
    
    @Override
    public int getVersion() {
        return version;
    }
    
    @Override
    public String eventType() {
        return this.getClass().getSimpleName();
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof BaseDomainEvent that)) return false;
        return Objects.equals(eventId, that.eventId);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(eventId);
    }
    
    @Override
    public String toString() {
        return String.format("%s[eventId=%s, aggregateId=%s, occurredOn=%s]",
            eventType(), eventId, aggregateId, occurredOn);
    }
}
