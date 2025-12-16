package com.mimhus.authorization.infrastructure.repository.impl;

import com.mimhus.authorization.domain.model.entity.Resource;
import com.mimhus.authorization.domain.model.id.ResourceId;
import com.mimhus.authorization.domain.repository.ResourceRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class JpaResourceRepositoryImpl implements ResourceRepository {
    @Override
    public Optional<Resource> findById(ResourceId id) {
        return Optional.empty();
    }

    @Override
    public Optional<Resource> findByCode(String code) {
        return Optional.empty();
    }

    @Override
    public List<Resource> findAll() {
        return List.of();
    }

    @Override
    public Resource save(Resource role) {
        return null;
    }

    @Override
    public void delete(ResourceId id) {

    }
}
