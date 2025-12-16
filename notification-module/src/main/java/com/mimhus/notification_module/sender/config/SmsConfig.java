package com.mimhus.notification_module.sender.config;

import org.springframework.context.annotation.Configuration;

@Configuration
public class SmsConfig {
    // Twilio configuration would go here
    // But Twilio is initialized in TwilioSmsSender via environment variables
}