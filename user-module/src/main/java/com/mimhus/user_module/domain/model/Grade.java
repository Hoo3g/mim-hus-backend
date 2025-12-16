package com.mimhus.user_module.domain.model;

import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Getter
@Builder
@ToString
@EqualsAndHashCode(of = "id")
public class Grade {
    private final UUID id;
    @NonNull
    private final String code;
    @NonNull
    private final String name;
    private final String level;  // THCS, THPT
    private final boolean isActive;
    private final Integer displayOrder;
    private final Instant createdAt;
    private final Instant updatedAt;
}