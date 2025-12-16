package com.mimhus.authorization.infrastructure.repository.impl;

import com.mimhus.authorization.domain.model.entity.Action;
import com.mimhus.authorization.domain.model.id.ActionId;
import com.mimhus.authorization.domain.repository.ActionRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class JpaActionRepositoryImpl implements ActionRepository {
    @Override
    public Optional<Action> findById(ActionId id) {
        return Optional.empty();
    }

    @Override
    public Optional<Action> findByCode(String code) {
        return Optional.empty();
    }

    @Override
    public List<Action> findAll() {
        return List.of();
    }

    @Override
    public Action save(Action role) {
        return null;
    }

    @Override
    public void delete(ActionId id) {

    }
}
