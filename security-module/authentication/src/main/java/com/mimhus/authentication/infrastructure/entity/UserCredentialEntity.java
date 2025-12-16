package com.mimhus.authentication.infrastructure.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "user_credentials")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Builder
public class UserCredentialEntity {

    @Id
    private UUID id;
    private String username;
    private String email;
    private String passwordHash;
    private boolean enabled;
    private boolean accountLocked;
    private Instant createdAt;
    private Instant updatedAt;

}