package com.mimhus.user_module.application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
public class UpdateProfileRequest {
    private String bio;
    private String address;
    private String city;
    private String district;
}
