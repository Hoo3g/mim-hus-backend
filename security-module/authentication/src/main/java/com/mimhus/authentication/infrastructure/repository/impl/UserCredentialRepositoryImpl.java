package com.mimhus.authentication.infrastructure.repository.impl;

import com.mimhus.authentication.domain.model.UserCredential;
import com.mimhus.authentication.domain.repository.UserCredentialRepository;
import com.mimhus.authentication.infrastructure.entity.UserCredentialEntity;
import com.mimhus.authentication.infrastructure.mapper.UserCredentialMapper;
import com.mimhus.authentication.infrastructure.repository.jpa.JpaUserCredentialRepositoryAdapter;
import com.mimhus.shared_kernel.domain.id.UserId;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public class UserCredentialRepositoryImpl implements UserCredentialRepository {

    private final JpaUserCredentialRepositoryAdapter userCredentialRepositoryAdapter;
    private final UserCredentialMapper userCredentialMapper;

    public UserCredentialRepositoryImpl(JpaUserCredentialRepositoryAdapter userCredentialRepositoryAdapter, UserCredentialMapper userCredentialMapper) {
        this.userCredentialRepositoryAdapter = userCredentialRepositoryAdapter;
        this.userCredentialMapper = userCredentialMapper;
    }

    @Override
    public Optional<UserCredential> findById(UserId userId) {
        return userCredentialRepositoryAdapter.findById(UUID.fromString(userId.value()))
                .map(userCredentialMapper::toDomain);
    }

    @Override
    public Optional<UserCredential> findByUsername(String username) {
        return userCredentialRepositoryAdapter.findByUsername(username)
                .map(userCredentialMapper::toDomain);
    }

    @Override
    public Optional<UserCredential> findByEmail(String email) {
        return userCredentialRepositoryAdapter.findByEmail(email)
                .map(userCredentialMapper::toDomain);
    }

    @Override
    public UserCredential save(UserCredential user) {
        UserCredentialEntity userCredentialEntity = userCredentialRepositoryAdapter.save(
                userCredentialMapper.toEntity(user));
        return userCredentialMapper.toDomain(userCredentialEntity);
    }

    @Override
    public void delete(UserId userId) {
        userCredentialRepositoryAdapter.deleteById(UUID.fromString(userId.value()));
    }
}
