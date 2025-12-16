package com.mimhus.authentication.application.usecase;

import com.mimhus.authentication.domain.model.UserCredential;
import com.mimhus.authentication.domain.service.UserCredentialService;
import com.mimhus.shared_kernel.domain.id.UserId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Transactional
public class UserCredentialUseCase {

    private final UserCredentialService userCredentialService;

    public UserCredentialUseCase(UserCredentialService userCredentialService) {
        this.userCredentialService = userCredentialService;
    }

    public UserCredential registerUser(String username, String email, String rawPassword) {
        return userCredentialService.createUser(username, email, rawPassword);
    }

    public Optional<UserCredential> findByUsername(String username) {
        return userCredentialService.findByUsername(username);
    }

    public Optional<UserCredential> findByEmail(String email) {
        return userCredentialService.findByEmail(email);
    }

    public boolean existsByUsername(String username) {
        return userCredentialService.existsByUsername(username);
    }


    public boolean existsByEmail(String email) {
        return userCredentialService.existsByEmail(email);
    }

    public void changePassword(UserId userId, String newPassword) {
        userCredentialService.updatePassword(userId, newPassword);
    }

    public void lockUser(UserId userId) {
        userCredentialService.lockUser(userId);
    }

    public void unlockUser(UserId userId) {
        userCredentialService.unlockUser(userId);
    }

    public void deleteUser(UserId userId) {
        userCredentialService.deleteUser(userId);
    }

    public Optional<UserCredential> findById(UserId userId) {
        return userCredentialService.findById(userId);
    }
}
