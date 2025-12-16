package com.mimhus.notification_module.composer.domain.exception;

public class ChannelNotSupportedException extends RuntimeException {
    public ChannelNotSupportedException(String message) {
        super(message);
    }
    
    public ChannelNotSupportedException(String message, Throwable cause) {
        super(message, cause);
    }
}