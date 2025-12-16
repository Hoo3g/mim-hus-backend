package com.mimhus.authentication.domain.service;

public interface PasswordService {
    String hashPassword(String rawPassword);
    boolean matches(String rawPassword, String hashedPassword);
}
