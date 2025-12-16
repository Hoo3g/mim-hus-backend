package com.mimhus.user_module.application.dto.parent;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CreateCompanyRequest {
    private String userId;
    private String fullName;
    private String email;
    private String phone;
    private String avatarUrl;
    private String address;
    private String city;
    private String district;
}