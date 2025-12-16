package com.mimhus.authorization.domain.repository;

import com.mimhus.authorization.domain.model.entity.Action;
import com.mimhus.authorization.domain.model.id.ActionId;

import java.util.List;
import java.util.Optional;

public interface ActionRepository {
    Optional<Action> findById (ActionId id);
    Optional<Action> findByCode (String code);
    List<Action> findAll();
    Action save (Action role);
    void delete (ActionId id);
}
