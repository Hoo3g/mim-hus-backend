package com.mimhus.authentication.infrastructure.repository.impl;

import com.mimhus.authentication.domain.model.id.RefreshTokenId;
import com.mimhus.authentication.domain.model.token.RefreshToken;
import com.mimhus.authentication.domain.model.token.TokenStatus;
import com.mimhus.authentication.domain.repository.RefreshTokenRepository;
import com.mimhus.authentication.infrastructure.entity.RefreshTokenEntity;
import com.mimhus.authentication.infrastructure.mapper.RefreshTokenMapper;
import com.mimhus.authentication.infrastructure.repository.jpa.JpaRefreshTokenRepositoryAdapter;
import com.mimhus.shared_kernel.domain.id.UserId;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class JpaRefreshTokenRepositoryImpl implements RefreshTokenRepository {

    private final JpaRefreshTokenRepositoryAdapter jpaRefreshTokenRepositoryAdapter;
    private final RefreshTokenMapper refreshTokenMapper;

    public JpaRefreshTokenRepositoryImpl(JpaRefreshTokenRepositoryAdapter jpaRefreshTokenRepositoryAdapter, RefreshTokenMapper refreshTokenMapper) {
        this.jpaRefreshTokenRepositoryAdapter = jpaRefreshTokenRepositoryAdapter;
        this.refreshTokenMapper = refreshTokenMapper;
    }

    @Override
    public Optional<RefreshToken> findById(RefreshTokenId id) {
        return jpaRefreshTokenRepositoryAdapter
                .findById(UUID.fromString(id.value()))
                .map(refreshTokenMapper::toDomain);
    }

    @Override
    public Optional<RefreshToken> findByToken(String refreshToken) {
        return jpaRefreshTokenRepositoryAdapter
                .findByRefreshToken(refreshToken)
                .map(refreshTokenMapper::toDomain);
    }

    @Override
    public List<RefreshToken> findAllByUserIdAndStatusActive(UserId userId) {
        List<RefreshTokenEntity> list = jpaRefreshTokenRepositoryAdapter.findAllByUserIdAndStatusActive(
                UUID.fromString(userId.value()));
        return refreshTokenMapper.toDomainList(list);
    }

    @Override
    public List<RefreshToken> findByUserId(UserId userId) {
        List<RefreshTokenEntity> list = jpaRefreshTokenRepositoryAdapter.findRefreshTokensByUserId(userId);
        return refreshTokenMapper.toDomainList(list);
    }

    @Override
    public RefreshToken save(RefreshToken refreshToken) {
        RefreshTokenEntity refreshTokenEntity = jpaRefreshTokenRepositoryAdapter.save(
                refreshTokenMapper.toEntity(refreshToken));

        return refreshTokenMapper.toDomain(refreshTokenEntity);
    }

    @Override
    public void deleteRefreshTokenByTokenId(RefreshTokenId id) {
        jpaRefreshTokenRepositoryAdapter.deleteById(UUID.fromString(id.value()));
    }

    @Override
    public void deleteByUserId(UserId userId) {
        jpaRefreshTokenRepositoryAdapter.deleteByUserId(userId);
    }

    @Override
    public void deleteAllByExpiresAtBefore(Instant instant) {

    }

    @Override
    public Optional<RefreshToken> findOldestByUserIdAndStatus(UserId userId, TokenStatus status) {
        return Optional.empty();
    }

    @Override
    public long countByUserIdAndStatus(UserId userId, TokenStatus status) {
        return jpaRefreshTokenRepositoryAdapter.countByUserIdAndStatus(UUID.fromString(userId.value()),
                status);
    }

    @Override
    public void deleteAllByStatusAndExpiresAtBefore(TokenStatus status, Instant instant) {
        jpaRefreshTokenRepositoryAdapter.deleteAllByStatusAndExpiresAtBefore(status, instant);
    }
}
