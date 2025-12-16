package com.mimhus.authorization.domain.repository;

import com.mimhus.authorization.domain.model.entity.Resource;
import com.mimhus.authorization.domain.model.id.ResourceId;

import java.util.List;
import java.util.Optional;

public interface ResourceRepository {
    Optional<Resource> findById (ResourceId id);
    Optional<Resource> findByCode (String code);
    List<Resource> findAll();
    Resource save (Resource role);
    void delete (ResourceId id);
}
