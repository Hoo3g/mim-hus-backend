package com.mimhus.authentication.domain.service;

import com.mimhus.authentication.domain.model.UserCredential;
import com.mimhus.shared_kernel.domain.id.UserId;

import java.util.Optional;

public interface UserCredentialService {
    Optional<UserCredential> findById(UserId userId);
    Optional<UserCredential> findByUsername(String username);
    Optional<UserCredential> findByEmail(String email);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
    UserCredential createUser(String username, String email, String rawPassword);
    void updatePassword(UserId userId, String newPassword);
    void lockUser(UserId userId);
    void unlockUser(UserId userId);
    void deleteUser(UserId userId);
}
