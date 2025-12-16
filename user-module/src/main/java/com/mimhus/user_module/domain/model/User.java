package com.mimhus.user_module.domain.model;

import com.mimhus.shared_kernel.domain.id.UserId;
import lombok.Getter;
import lombok.NonNull;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

import java.time.Instant;

@Getter
@ToString
@SuperBuilder
public abstract class User {

    @NonNull
    protected final UserId userId;

    @NonNull
    protected final String fullName;

    protected final String email;
    protected final String phone;
    protected final String avatarUrl;

    protected final boolean isVerified;
    protected final boolean isActive;
    protected final boolean locked;

    protected final Instant createdAt;
    protected final Instant updatedAt;

    protected final ProfileType profileType;

    protected User(
            @NonNull UserId userId,
            @NonNull String fullName,
            String email,
            String phone,
            String avatarUrl,
            boolean isVerified,
            boolean isActive,
            boolean locked,
            Instant createdAt,
            Instant updatedAt,
            ProfileType profileType
    ) {
        this.userId = userId;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.avatarUrl = avatarUrl;
        this.isVerified = isVerified;
        this.isActive = isActive;
        this.locked = locked;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.profileType = profileType;
    }
}
