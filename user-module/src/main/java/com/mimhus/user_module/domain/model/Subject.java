package com.mimhus.user_module.domain.model;

import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Getter
@Builder
@ToString
@EqualsAndHashCode(of = "id")
public class Subject {
    private final UUID id;
    @NonNull
    private final String code;
    @NonNull
    private final String name;
    private final String description;
    private final String category;
    private final boolean isActive;
    private final Integer displayOrder;
    private final Instant createdAt;
    private final Instant updatedAt;
}