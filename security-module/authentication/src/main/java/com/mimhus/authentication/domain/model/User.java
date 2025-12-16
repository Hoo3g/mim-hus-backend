package com.mimhus.authentication.domain.model;

import com.mimhus.shared_kernel.domain.id.UserId;
import lombok.*;

import java.time.Instant;

@Builder
@AllArgsConstructor
@Getter
@Setter
@Data
public class User {

    private UserId id;
    private String username;
    private String email;
    private String passwordHash;
    private String fullName;
    private String phone;
    private String avatarUrl;
    private boolean isVerified;
    private boolean isActive;

    private boolean locked;
    private Instant lockedUntil;

    private String meta;

    private Instant createdAt;
    private Instant updatedAt;
}