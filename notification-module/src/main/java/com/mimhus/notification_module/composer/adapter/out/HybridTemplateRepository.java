package com.mimhus.notification_module.composer.adapter.out;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mimhus.notification_module.composer.adapter.out.persistence.JpaTemplateRepository;
import com.mimhus.notification_module.composer.adapter.out.persistence.TemplateEntity;
import com.mimhus.notification_module.composer.application.port.out.TemplateRepository;
import com.mimhus.notification_module.composer.application.service.EmailTemplateFactory;
import com.mimhus.notification_module.composer.domain.model.Template;
import com.mimhus.notification_module.composer.enums.PolicyType;
import com.mimhus.notification_module.composer.domain.model.TemplateContent;
import com.mimhus.notification_module.composer.valueobjects.TemplateId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository("hybridTemplateRepository")
@RequiredArgsConstructor
    public class HybridTemplateRepository implements TemplateRepository {

    private final JpaTemplateRepository jpaRepository;
    private final EmailTemplateFactory templateFactory;
    private final InMemoryTemplateRepository fallbackRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public Optional<Template> findById(TemplateId id) {
        return jpaRepository.findById(id.getValue())
                .map(this::toDomain)
                .or(() -> fallbackRepository.findById(id));
    }

    @Override
    public Optional<Template> findByName(String name) {
        try {
            PolicyType policyType = PolicyType.valueOf(name.toUpperCase());
            return jpaRepository.findByTypeAndChannel(policyType, "EMAIL")
                    .map(this::toDomain)
                    .or(() -> fallbackRepository.findByName(name));
        } catch (IllegalArgumentException e) {
            return fallbackRepository.findByName(name);
        }
    }

    @Override
    public Optional<Template> findByPolicyType(PolicyType policyType) {
        return jpaRepository.findByTypeAndChannel(policyType, "EMAIL")
                .map(this::toDomain)
                .or(() -> fallbackRepository.findByPolicyType(policyType));
    }

    @Override
    public void save(Template template) {
        TemplateEntity entity = new TemplateEntity();
        entity.setId(template.getId().getValue());
        entity.setType(template.getPolicyType());
        entity.setChannel("EMAIL");
        entity.setSubjectTemplate(template.getContent().getSubject());
        entity.setBodyTemplate(template.getContent().getHtmlBody());

        try {
            String json = objectMapper.writeValueAsString(template.getContent().extractVariables());
            entity.setRequiredVariablesJson(json);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize required variables", e);
        }

        entity.setActive(true);
        jpaRepository.save(entity);
    }

    private Template toDomain(TemplateEntity entity) {
        Map<String, String> variables = new HashMap<>();
        if (entity.getRequiredVariablesJson() != null) {
            try {
                variables = objectMapper.readValue(
                        entity.getRequiredVariablesJson(),
                        new TypeReference<Map<String, String>>() {}  // <-- đây
                );
            } catch (JsonProcessingException e) {
                // fallback an toàn
                variables = Collections.emptyMap();
            }
        }

        String html = entity.getBodyTemplate() != null
                ? entity.getBodyTemplate()
                : templateFactory.loadTemplate(entity.getType().name().toLowerCase());

        TemplateContent content = new TemplateContent(
                entity.getSubjectTemplate(), // subject
                entity.getBodyTemplate(),    // textBody
                html,                    // htmlBody
                variables
        );

        return new Template(
                TemplateId.of(entity.getId()),
                entity.getType().name().toLowerCase(),
                content,
                entity.getType()
        );
    }
}
