package com.mimhus.notification_module.composer.application.policy;

import com.mimhus.notification_module.composer.domain.model.Recipient;
import com.mimhus.notification_module.composer.domain.policy.NotificationPolicy;

import java.util.*;

public class OtpRequestedPolicy implements NotificationPolicy {
    
    @Override
    public List<Recipient> resolveRecipients(Map<String, Object> eventData) {
        // OTP gửi trực tiếp cho user yêu cầu
        String userId = (String) eventData.get("userId");
        String email = (String) eventData.get("email");
        String phoneNumber = (String) eventData.get("phoneNumber");
        
        Recipient recipient = Recipient.builder()
            .userId(userId)
            .email(email)
            .phoneNumber(phoneNumber)
            .build();
        
        return Collections.singletonList(recipient);
    }
    
    @Override
    public Map<String, String> prepareTemplateData(Map<String, Object> eventData) {
        Map<String, String> data = new HashMap<>();
        data.put("otpCode", String.valueOf(eventData.get("otpCode")));
        data.put("expiryMinutes", String.valueOf(eventData.getOrDefault("expiryMinutes", "5")));
        return data;
    }
    
    @Override
    public String getTemplateId() {
        return "otp_requested";
    }
    
    @Override
    public List<String> getChannels() {
        return Arrays.asList("EMAIL", "SMS");
    }
}
