package com.mimhus.order_module.application.port.out;

import java.util.Map;

public interface NotificationPort {
    void notifyOrderCreated(String orderId, String posterId, Map<String, String> variables);
    void notifyApplicationSubmitted(String applicationId, String orderId, String posterId, Map<String, String> variables);
    void notifyApplicationApproved(String applicationId, String applicantId, Map<String, String> variables);
    void notifyApplicationRejected(String applicationId, String applicantId, String reason, Map<String, String> variables);
}