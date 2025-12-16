package com.mimhus.authentication.domain.service.impl;

import com.mimhus.authentication.domain.model.UserCredential;
import com.mimhus.authentication.domain.repository.UserCredentialRepository;
import com.mimhus.authentication.domain.service.PasswordService;
import com.mimhus.authentication.domain.service.UserCredentialService;
import com.mimhus.shared_kernel.domain.id.UserId;

import java.time.Instant;
import java.util.Optional;

public class UserCredentialServiceImpl implements UserCredentialService {

    private final UserCredentialRepository userCredentialRepository;
    private final PasswordService passwordService;

    public UserCredentialServiceImpl(UserCredentialRepository userRepository, PasswordService passwordService) {
        this.userCredentialRepository = userRepository;
        this.passwordService = passwordService;
    }

    @Override
    public Optional<UserCredential> findById(UserId userId) {
        return userCredentialRepository.findById(userId);
    }

    @Override
    public Optional<UserCredential> findByUsername(String username) {
        return userCredentialRepository.findByUsername(username);
    }

    @Override
    public Optional<UserCredential> findByEmail(String email) {
        return userCredentialRepository.findByEmail(email);
    }

    @Override
    public boolean existsByUsername(String username) {
        return userCredentialRepository.findByUsername(username).isPresent();
    }

    @Override
    public boolean existsByEmail(String email) {
        return userCredentialRepository.findByEmail(email).isPresent();
    }

    @Override
    public UserCredential createUser(String username, String email, String rawPassword) {
        if (existsByUsername(username)) {
            throw new IllegalArgumentException("Username already exists");
        }

        if (existsByEmail(email)) {
            throw new IllegalArgumentException("Email already exists");
        }

        String passwordHash = passwordService.hashPassword(rawPassword);
        Instant now = Instant.now();

        UserCredential userCredential = UserCredential.builder()
                .id(UserId.generate())
                .username(username)
                .email(email)
                .passwordHash(passwordHash)
                .accountLocked(false)
                .enabled(true)
                .createdAt(now)
                .updatedAt(now)
                .build();

        return userCredentialRepository.save(userCredential);
    }

    @Override
    public void updatePassword(UserId userId, String newPassword) {
        UserCredential userCredential = userCredentialRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("UserCredential not found"));

        String hashPassword = passwordService.hashPassword(newPassword);
        Instant now = Instant.now();

        UserCredential updateUser = UserCredential.builder()
                .id(userCredential.getId())
                .username(userCredential.getUsername())
                .email(userCredential.getEmail())
                .passwordHash(hashPassword)
                .accountLocked(userCredential.isAccountLocked())
                .enabled(userCredential.isEnabled())
                .updatedAt(now)
                .build();

        userCredentialRepository.save(updateUser);
    }

    @Override
    public void lockUser(UserId userId) {
        UserCredential userCredential = userCredentialRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("UserCredential not found"));

        if (userCredential.isAccountLocked()) {
            return;
        }
        userCredential.lock();
        userCredentialRepository.save(userCredential);
    }

    @Override
    public void unlockUser(UserId userId) {
        UserCredential userCredential = userCredentialRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("UserCredential not found"));

        if (!userCredential.isAccountLocked()) {
            return;
        }
        userCredential.unlock();
        userCredentialRepository.save(userCredential);
    }

    @Override
    public void deleteUser(UserId userId) {
        userCredentialRepository.delete(userId);
    }
}
