package com.mimhus.notification_module.sender.domain.model;

import lombok.Getter;

import java.time.Duration;
import java.time.Instant;

@Getter
public class RetryPolicy {
    private int currentAttempt;
    private final int maxAttempts;
    private Instant nextRetryTime;
    private final Duration baseDelay;
    private final double backoffMultiplier;
    
    public RetryPolicy(int maxAttempts, Duration baseDelay, double backoffMultiplier) {
        this.currentAttempt = 0;
        this.maxAttempts = maxAttempts;
        this.baseDelay = baseDelay;
        this.backoffMultiplier = backoffMultiplier;
        this.nextRetryTime = Instant.now();
    }
    
    public static RetryPolicy defaultPolicy() {
        return new RetryPolicy(3, Duration.ofMinutes(5), 2.0);
    }
    
    public static RetryPolicy noRetry() {
        return new RetryPolicy(0, Duration.ZERO, 1.0);
    }
    
    public void incrementAttempt() {
        currentAttempt++;
        long delaySeconds = (long) (baseDelay.getSeconds() * Math.pow(backoffMultiplier, currentAttempt - 1));
        nextRetryTime = Instant.now().plusSeconds(delaySeconds);
    }
    
    public boolean canRetry() {
        return currentAttempt < maxAttempts;
    }
    
    public boolean isTimeForRetry() {
        return Instant.now().isAfter(nextRetryTime);
    }

}