package com.mimhus.notification_module.composer.domain.model;

import com.mimhus.notification_module.composer.enums.PolicyType;
import com.mimhus.notification_module.composer.valueobjects.TemplateId;
import lombok.Getter;

import java.util.Objects;

@Getter
public class Template {
    private final TemplateId id;
    private final String name;
    private final TemplateContent content;
    private final PolicyType policyType;
    
    public Template(TemplateId id, String name, TemplateContent content, PolicyType policyType) {
        this.id = Objects.requireNonNull(id, "Template ID cannot be null");
        this.name = Objects.requireNonNull(name, "Template name cannot be null");
        this.content = Objects.requireNonNull(content, "Template content cannot be null");
        this.policyType = Objects.requireNonNull(policyType, "Policy type cannot be null");
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Template template = (Template) o;
        return Objects.equals(id, template.id);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
