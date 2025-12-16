package com.mimhus.authentication.infrastructure.mapper;

import com.mimhus.authentication.domain.model.id.RefreshTokenId;
import com.mimhus.authentication.domain.model.token.RefreshToken;
import com.mimhus.authentication.infrastructure.entity.RefreshTokenEntity;
import com.mimhus.shared_kernel.domain.id.UserId;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class RefreshTokenMapper {

    public RefreshToken toDomain (RefreshTokenEntity entity) {
        if (entity == null) {
            return null;
        }

        return RefreshToken.builder()
                .id(RefreshTokenId.of(String.valueOf(entity.getId())))
                .userId(UserId.of(String.valueOf(entity.getUserId())))
                .refreshToken(entity.getRefreshToken())
                .status(entity.getStatus())
                .issuedAt(entity.getIssuedAt())
                .expiresAt(entity.getExpiresAt())
                .build();
    }

    public List<RefreshToken> toDomainList (List<RefreshTokenEntity> entities) {
        if (entities.isEmpty()) {
            return null;
        }

        return entities.stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    public RefreshTokenEntity toEntity (RefreshToken domain) {
        if (domain == null) {
            return null;
        }

        return RefreshTokenEntity.builder()
                .id(UUID.fromString(domain.getId().value()))
                .refreshToken(domain.getRefreshToken())
                .userId(UUID.fromString(domain.getUserId().value()))
                .status(domain.getStatus())
                .issuedAt(domain.getIssuedAt())
                .expiresAt(domain.getExpiresAt())
                .build();
    }

    public List<RefreshTokenEntity> toEntityList(List<RefreshToken> domains) {
        if (domains.isEmpty()) {
            return null;
        }
        return domains.stream()
                .map(this::toEntity)
                .collect(Collectors.toList());
    }

}
