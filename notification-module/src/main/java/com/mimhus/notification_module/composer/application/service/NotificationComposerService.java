package com.mimhus.notification_module.composer.application.service;


import com.mimhus.notification_module.composer.domain.exception.RecipientNotFoundException;
import com.mimhus.notification_module.composer.domain.model.Recipient;
import com.mimhus.notification_module.composer.domain.model.Template;
import com.mimhus.notification_module.composer.domain.event.NotificationComposedEvent;
import com.mimhus.notification_module.composer.domain.exception.TemplateNotFoundException;
import com.mimhus.notification_module.composer.domain.policy.NotificationPolicy;
import com.mimhus.notification_module.composer.domain.policy.PolicyRegistry;
import com.mimhus.notification_module.composer.application.port.out.TemplateRepository;
import com.mimhus.notification_module.composer.domain.service.RecipientResolver;
import com.mimhus.notification_module.composer.domain.service.TemplateResolver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Map;

@Service
public class NotificationComposerService {

    private static final Logger log = LoggerFactory.getLogger(NotificationComposerService.class);

    private final PolicyRegistry policyRegistry;
    private final TemplateRepository templateRepository;
    private final TemplateResolver templateResolver;
    private final RecipientResolver recipientResolver;

    public NotificationComposerService(PolicyRegistry policyRegistry,
                                       @Qualifier("hybridTemplateRepository") TemplateRepository templateRepository,
                                       TemplateResolver templateResolver,
                                       RecipientResolver recipientResolver) {
        this.policyRegistry = policyRegistry;
        this.templateRepository = templateRepository;
        this.templateResolver = templateResolver;
        this.recipientResolver = recipientResolver;
    }

    @Transactional
    public NotificationComposedEvent composeNotification(
            String eventType,
            Map<String, Object> eventData) {

        log.info("Composing notification for eventType: {}", eventType);

        try {
            // Lấy policy dựa trên event type
            NotificationPolicy policy = policyRegistry.getPolicyByEventType(eventType);
            log.debug("Policy resolved: {}", policy.getClass().getSimpleName());

            // Tìm template
            Template template = templateRepository.findByName(policy.getTemplateId())
                    .orElseThrow(() -> new TemplateNotFoundException(
                            "Template not found: " + policy.getTemplateId()));
            log.debug("Template found: {}", template.getName());

            // Resolve recipients
            List<Recipient> recipients = recipientResolver.resolve(policy, eventData);

            //Validate recipients
            if (recipients == null || recipients.isEmpty()) {
                log.warn("No recipients found for eventType: {}", eventType);
                throw new RecipientNotFoundException(
                        "No recipients found for event: " + eventType);
            }
            log.info("Recipients resolved: {} recipient(s)", recipients.size());

            // Prepare template data
            Map<String, String> templateData = policy.prepareTemplateData(eventData);
            log.debug("Template data prepared with {} variables", templateData.size());

            //Validate required variables
            validateTemplateData(template, templateData);

            // Render template
            TemplateResolver.ResolvedTemplate resolved =
                    templateResolver.resolve(template, templateData);
            log.debug("Template rendered: subject='{}'", resolved.getSubject());

            // Get channels
            List<String> channels = policy.getChannels();
            log.debug("Channels: {}", channels);

            // Create event
            NotificationComposedEvent event = new NotificationComposedEvent(
                    resolved.getSubject(),
                    resolved.getBodyText(),
                    resolved.getBodyHtml(),
                    recipients,
                    channels
            );

            log.info("Notification composed successfully: {} recipient(s), {} channel(s)",
                    recipients.size(), channels.size());

            return event;

        } catch (TemplateNotFoundException | RecipientNotFoundException e) {
            log.error("Failed to compose notification: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("Unexpected error composing notification: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to compose notification", e);
        }
    }

    private void validateTemplateData(Template template, Map<String, String> templateData) {
        List<String> missingVariables = template.getContent().getMissingVariables(templateData);

        if (!missingVariables.isEmpty()) {
            log.warn("Missing template variables: {}", missingVariables);
            // Có thể throw exception hoặc chỉ warning tùy business logic
            // throw new InvalidTemplateDataException("Missing variables: " + missingVariables);
        }
    }
}