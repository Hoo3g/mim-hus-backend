package com.mimhus.authentication.infrastructure.mapper;

import com.mimhus.authentication.domain.model.UserCredential;
import com.mimhus.authentication.infrastructure.entity.UserCredentialEntity;
import com.mimhus.shared_kernel.domain.id.UserId;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class UserCredentialMapper {

    public UserCredential toDomain (UserCredentialEntity entity) {
        if (entity == null) {
            return null;
        }

        return UserCredential.builder()
                .id(UserId.of(String.valueOf(entity.getId())))
                .email(entity.getEmail())
                .enabled(entity.isEnabled())
                .accountLocked(entity.isAccountLocked())
                .username(entity.getUsername())
                .passwordHash(entity.getPasswordHash())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }

    public List<UserCredential> toDomainList (List<UserCredentialEntity> entities) {
        if (entities.isEmpty()) {
            return null;
        }

        return entities.stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    public UserCredentialEntity toEntity (UserCredential domain) {
        if (domain == null) {
            return null;
        }

        return UserCredentialEntity.builder()
                .id(UUID.fromString(domain.getId().value()))
                .email(domain.getEmail())
                .enabled(domain.isEnabled())
                .accountLocked(domain.isAccountLocked())
                .username(domain.getUsername())
                .passwordHash(domain.getPasswordHash())
                .createdAt(domain.getCreatedAt())
                .updatedAt(domain.getUpdatedAt())
                .build();
    }

    public List<UserCredentialEntity> toEntityList(List<UserCredential> domains) {
        if (domains.isEmpty()) {
            return null;
        }
        return domains.stream()
                .map(this::toEntity)
                .collect(Collectors.toList());
    }
}
