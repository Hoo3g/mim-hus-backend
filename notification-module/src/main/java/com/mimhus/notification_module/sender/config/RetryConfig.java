package com.mimhus.notification_module.sender.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RetryConfig {
    
    @Bean
    public RetryConfiguration retryConfiguration() {
        return new RetryConfiguration(
            3,              // maxAttempts
            300,            // baseDelaySeconds (5 minutes)
            2.0             // backoffMultiplier
        );
    }
    
    public static class RetryConfiguration {
        private final int maxAttempts;
        private final long baseDelaySeconds;
        private final double backoffMultiplier;
        
        public RetryConfiguration(int maxAttempts, long baseDelaySeconds, 
                                 double backoffMultiplier) {
            this.maxAttempts = maxAttempts;
            this.baseDelaySeconds = baseDelaySeconds;
            this.backoffMultiplier = backoffMultiplier;
        }
        
        public int getMaxAttempts() { return maxAttempts; }
        public long getBaseDelaySeconds() { return baseDelaySeconds; }
        public double getBackoffMultiplier() { return backoffMultiplier; }
    }
}