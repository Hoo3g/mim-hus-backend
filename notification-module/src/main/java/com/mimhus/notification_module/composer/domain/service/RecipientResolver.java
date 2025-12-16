package com.mimhus.notification_module.composer.domain.service;

import com.mimhus.notification_module.composer.domain.model.Recipient;
import com.mimhus.notification_module.composer.domain.exception.RecipientNotFoundException;
import com.mimhus.notification_module.composer.domain.policy.NotificationPolicy;

import java.util.List;
import java.util.Map;

public class RecipientResolver {
    
    public List<Recipient> resolve(NotificationPolicy policy, Map<String, Object> eventData) {
        List<Recipient> recipients = policy.resolveRecipients(eventData);
        
        if (recipients == null || recipients.isEmpty()) {
            throw new RecipientNotFoundException("No recipients found for the given event data");
        }
        
        return recipients;
    }
    
    public List<Recipient> resolveWithFilter(NotificationPolicy policy, 
                                             Map<String, Object> eventData,
                                             RecipientFilter filter) {
        List<Recipient> recipients = resolve(policy, eventData);
        return recipients.stream()
            .filter(filter::matches)
            .toList();
    }
    
    @FunctionalInterface
    public interface RecipientFilter {
        boolean matches(Recipient recipient);
    }
}