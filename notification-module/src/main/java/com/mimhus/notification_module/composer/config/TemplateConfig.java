package com.mimhus.notification_module.composer.config;

import com.mimhus.notification_module.composer.domain.service.RecipientResolver;
import com.mimhus.notification_module.composer.domain.service.TemplateResolver;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TemplateConfig {
    
    @Bean
    public TemplateResolver templateResolver() {
        return new TemplateResolver();
    }
    
    @Bean
    public RecipientResolver recipientResolver() {
        return new RecipientResolver();
    }
}
