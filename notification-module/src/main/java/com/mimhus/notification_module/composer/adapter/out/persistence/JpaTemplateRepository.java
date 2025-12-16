package com.mimhus.notification_module.composer.adapter.out.persistence;

import com.mimhus.notification_module.composer.enums.PolicyType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface JpaTemplateRepository extends JpaRepository<TemplateEntity, String> {
    Optional<TemplateEntity> findByTypeAndChannel(PolicyType type, String channel);
}
