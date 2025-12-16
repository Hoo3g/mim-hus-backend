package com.mimhus.notification_module.composer.domain.policy;

import com.mimhus.notification_module.composer.domain.exception.PolicyNotFoundException;
import com.mimhus.notification_module.composer.enums.PolicyType;

import java.util.HashMap;
import java.util.Map;

public class PolicyRegistry {
    private final Map<PolicyType, NotificationPolicy> policies = new HashMap<>();
    
    public void register(PolicyType type, NotificationPolicy policy) {
        policies.put(type, policy);
    }
    
    public NotificationPolicy getPolicy(PolicyType type) {
        NotificationPolicy policy = policies.get(type);
        if (policy == null) {
            throw new PolicyNotFoundException("Policy not found for type: " + type);
        }
        return policy;
    }
    
    public NotificationPolicy getPolicyByEventType(String eventType) {
        PolicyType type = PolicyType.fromEventType(eventType);
        return getPolicy(type);
    }
    
    public boolean hasPolicy(PolicyType type) {
        return policies.containsKey(type);
    }
}