package com.mimhus.notification_module.composer.domain.exception;

public class NotificationPersistenceException extends RuntimeException {
    public NotificationPersistenceException(String message) {
        super(message);
    }
    
    public NotificationPersistenceException(String message, Throwable cause) {
        super(message, cause);
    }
}
