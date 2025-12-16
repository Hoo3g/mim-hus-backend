package com.mimhus.authentication.domain.repository;

import com.mimhus.authentication.domain.model.UserCredential;
import com.mimhus.shared_kernel.domain.id.UserId;

import java.util.Optional;

public interface UserCredentialRepository {
    Optional<UserCredential> findById(UserId userId);
    Optional<UserCredential> findByUsername(String username);
    Optional<UserCredential> findByEmail(String email);
    UserCredential save(UserCredential user);
    void delete(UserId userId);
}
