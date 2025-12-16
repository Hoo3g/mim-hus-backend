package com.mimhus.order_module.domain.exception;

public class InvalidPostStateException extends RuntimeException {
    public InvalidPostStateException(String message) {
        super(message);
    }
}
