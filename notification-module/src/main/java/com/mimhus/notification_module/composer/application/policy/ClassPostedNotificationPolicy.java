package com.mimhus.notification_module.composer.application.policy;

import com.mimhus.notification_module.composer.adapter.out.StudentFinderClient;
import com.mimhus.notification_module.composer.domain.model.Recipient;
import com.mimhus.notification_module.composer.domain.policy.NotificationPolicy;

import java.util.*;

public class ClassPostedNotificationPolicy implements NotificationPolicy {
    private final StudentFinderClient studentFinderClient;
    
    public ClassPostedNotificationPolicy(StudentFinderClient studentFinderClient) {
        this.studentFinderClient = studentFinderClient;
    }
    
    @Override
    public List<Recipient> resolveRecipients(Map<String, Object> eventData) {
        @SuppressWarnings("unchecked")
        Map<String, Object> variables = (Map<String, Object>) eventData.get("variables");

        if (variables == null) {
            System.err.println("No variables found in eventData");
            return List.of();
        }

        String subject = (String) variables.get("subjects");
        String grade = (String) variables.get("grade");

        return studentFinderClient.findMatchingStudents(subject, grade);
    }
    
    @Override
    public Map<String, String> prepareTemplateData(Map<String, Object> eventData) {
        Map<String, String> data = new HashMap<>();
        Map<String, Object> variables = (Map<String, Object>) eventData.get("variables");

        data.put("title", (String) variables.get("title"));
        data.put("subject", (String) variables.get("subjects"));
        data.put("grade", (String) variables.get("grade"));
        data.put("location", (String) variables.get("location"));
        data.put("schedule", (String) variables.get("schedule"));
        data.put("fee", (String) variables.get("fee"));
        return data;
    }
    
    @Override
    public String getTemplateId() {
        return "class-posted-notification";
    }
    
    @Override
    public List<String> getChannels() {
        return Arrays.asList("EMAIL", "WEB");
    }
}