package com.mimhus.authentication.domain.model;

import com.mimhus.shared_kernel.domain.id.UserId;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserCredential {
    private UserId id;
    private String username;
    private String email;
    private String passwordHash;
    private boolean enabled;
    private boolean accountLocked;
    private Instant createdAt;
    private Instant updatedAt;

    public void lock() {
        this.accountLocked = true;
    }

    public void unlock() {
        this.accountLocked = false;
    }

    public void disable() {
        this.enabled = false;
    }

    public void enable() {
        this.enabled = true;
    }
}
