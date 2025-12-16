package com.mimhus.notification_module.sender.domain.enums;

import lombok.Getter;

@Getter
public enum Channel {
    EMAIL("email"),
    SMS("sms"),
    WEB("web");
    
    private final String value;
    
    Channel(String value) {
        this.value = value;
    }

    public static Channel fromString(String value) {
        for (Channel channel : values()) {
            if (channel.value.equalsIgnoreCase(value)) {
                return channel;
            }
        }
        throw new IllegalArgumentException("Unknown channel: " + value);
    }
}