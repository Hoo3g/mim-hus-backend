package com.example.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentProfileDTO {
    private UUID id;
    private String fullName;
    private String avatarUrl;
    private String title;
    private String bio;
    private String phone;
    private List<String> skills;
    private String education; // JSON string
    private String gender;
    private LocalDateTime createdAt;
    
    // User info
    private UUID userId;
    private String email;
}
