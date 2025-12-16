package com.mimhus.shared_kernel.domain.event;

import java.time.Instant;
import java.util.UUID;

public interface DomainEvent {
    /**
     * ID duy nhất cho mỗi event (String để linh hoạt lưu JSON hoặc Kafka)
     */
    String getEventId();

    /**
     * Thời điểm event xảy ra
     */
    Instant getOccurredOn();

    /**
     * ID của Aggregate Root phát ra event
     */
    String getAggregateId();

    /**
     * Phiên bản event (dùng cho event sourcing hoặc backward compatibility)
     */
    int getVersion();

    /**
     * Tên loại event, ví dụ: OrderCreatedEvent
     */
    String eventType();
}
