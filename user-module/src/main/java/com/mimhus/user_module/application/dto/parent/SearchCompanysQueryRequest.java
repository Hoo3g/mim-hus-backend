package com.mimhus.user_module.application.dto.parent;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SearchCompanysQueryRequest {
    private String city;
    private String district;
    private Boolean isVerified;
    private Boolean isActive;
    private Boolean isLocked;
}