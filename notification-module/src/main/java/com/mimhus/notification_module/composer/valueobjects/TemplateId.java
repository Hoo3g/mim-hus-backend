package com.mimhus.notification_module.composer.valueobjects;

import lombok.Getter;

import java.util.Objects;

@Getter
public class TemplateId {
    private final String value;

    private TemplateId(String value) {
        this.value = Objects.requireNonNull(value);
    }

    public static TemplateId of(String value) {
        return new TemplateId(value);
    }

    public static TemplateId generate() {
        return new TemplateId(java.util.UUID.randomUUID().toString());
    }
}