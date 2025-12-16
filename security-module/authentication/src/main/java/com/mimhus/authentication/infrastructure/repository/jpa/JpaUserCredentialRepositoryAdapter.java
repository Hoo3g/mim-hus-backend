package com.mimhus.authentication.infrastructure.repository.jpa;

import com.mimhus.authentication.infrastructure.entity.UserCredentialEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface JpaUserCredentialRepositoryAdapter extends JpaRepository<UserCredentialEntity, UUID> {
    Optional<UserCredentialEntity> findByUsername(String username);
    Optional<UserCredentialEntity> findByEmail(String email);
}
