package com.mimhus.user_module.application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Builder
public class UpdateAddressRequest {
    private String companyId;
    private String address;
    private String city;
    private String district;
}