package com.mimhus.notification_module.composer.application.port.out;

import com.mimhus.notification_module.composer.enums.PolicyType;
import com.mimhus.notification_module.composer.domain.model.Template;
import com.mimhus.notification_module.composer.valueobjects.TemplateId;

import java.util.Optional;

public interface TemplateRepository {
    Optional<Template> findById(TemplateId id);
    Optional<Template> findByName(String name);
    Optional<Template> findByPolicyType(PolicyType policyType);
    void save(Template template);
}