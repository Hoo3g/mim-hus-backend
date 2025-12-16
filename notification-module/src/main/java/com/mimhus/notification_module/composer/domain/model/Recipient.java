package com.mimhus.notification_module.composer.domain.model;

import lombok.Getter;

import java.util.Objects;

@Getter
public class Recipient {
    private final String userId;
    private final String email;
    private final String phoneNumber;
    private final String name;
    
    private Recipient(Builder builder) {
        this.userId = Objects.requireNonNull(builder.userId, "User ID cannot be null");
        this.email = builder.email;
        this.phoneNumber = builder.phoneNumber;
        this.name = builder.name;
    }

    public boolean hasEmail() { return email != null && !email.isEmpty(); }
    public boolean hasPhoneNumber() { return phoneNumber != null && !phoneNumber.isEmpty(); }
    
    public static Builder builder() {
        return new Builder();
    }
    
    public static class Builder {
        private String userId;
        private String email;
        private String phoneNumber;
        private String name;
        
        public Builder userId(String userId) {
            this.userId = userId;
            return this;
        }
        
        public Builder email(String email) {
            this.email = email;
            return this;
        }
        
        public Builder phoneNumber(String phoneNumber) {
            this.phoneNumber = phoneNumber;
            return this;
        }
        
        public Builder name(String name) {
            this.name = name;
            return this;
        }
        
        public Recipient build() {
            return new Recipient(this);
        }
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Recipient recipient = (Recipient) o;
        return Objects.equals(userId, recipient.userId);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(userId);
    }
}