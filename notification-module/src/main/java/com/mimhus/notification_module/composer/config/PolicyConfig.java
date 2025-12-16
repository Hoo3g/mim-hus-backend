package com.mimhus.notification_module.composer.config;

import com.mimhus.notification_module.composer.adapter.out.StudentFinderClient;
import com.mimhus.notification_module.composer.enums.PolicyType;
import com.mimhus.notification_module.composer.application.policy.ClassPostedNotificationPolicy;
import com.mimhus.notification_module.composer.application.policy.OtpRequestedPolicy;
import com.mimhus.notification_module.composer.domain.policy.PolicyRegistry;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class PolicyConfig {
    
    @Bean
    public PolicyRegistry policyRegistry(StudentFinderClient studentFinderClient) {
        PolicyRegistry registry = new PolicyRegistry();
        
        registry.register(PolicyType.ORDER_CREATED,
            new ClassPostedNotificationPolicy(studentFinderClient));
        registry.register(PolicyType.OTP_REQUESTED, 
            new OtpRequestedPolicy());
        
        return registry;
    }
}