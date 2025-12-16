package com.mimhus.user_module.domain.model;

import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Getter
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class StudentAchievement {
    @NonNull
    private UUID id;
    @NonNull
    private String title;
    private String description;
    private String imageUrl;
    private Instant createdAt;
    private Instant updatedAt;
}
