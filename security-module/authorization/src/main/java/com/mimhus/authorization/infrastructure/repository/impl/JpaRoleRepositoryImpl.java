package com.mimhus.authorization.infrastructure.repository.impl;

import com.mimhus.authorization.domain.model.entity.Role;
import com.mimhus.authorization.domain.model.id.RoleId;
import com.mimhus.authorization.domain.repository.RoleRepository;
import com.mimhus.authorization.infrastructure.mapper.RoleMapper;
import com.mimhus.authorization.infrastructure.repository.jpa.JpaRoleRepositoryAdapter;
import com.mimhus.shared_kernel.domain.id.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class JpaRoleRepositoryImpl implements RoleRepository {
    
    private final JpaRoleRepositoryAdapter jpaRepository;
    private final RoleMapper mapper;
    
    @Override
    @Transactional(readOnly = true)
    public Optional<Role> findById(RoleId roleId) {
        return jpaRepository.findById(UUID.fromString(roleId.value()))
                .map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Role> findByCode(String code) {
        return jpaRepository.findByCode(code)
                .map(mapper::toDomain);
    }
    
    @Transactional(readOnly = true)
    @Override
    public List<Role> findRolesByUserId(UserId userId) {
        return mapper.toDomainList(
            jpaRepository.findByUserId(UUID.fromString(userId.value()))
        );
    }
    
    @Override
    @Transactional
    public void save(Role role) {
        var entity = mapper.toEntity(role);
        var saved = jpaRepository.save(entity);
        mapper.toDomain(saved);
    }
    
    @Override
    @Transactional
    public void delete(RoleId roleId) {
        jpaRepository.deleteById(UUID.fromString(roleId.value()));
    }
    
    @Transactional(readOnly = true)
    @Override
    public boolean existsByCode(String code) {
        return jpaRepository.existsByCode(code);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Role> findAll() {
        return mapper.toDomainList(jpaRepository.findAll());
    }
}