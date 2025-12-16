package com.mimhus.order_module.application.dto.reponse;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ApplicationInfo {
    private String applicationId;
    private String applicantId;
    private String applicantName;
    private String message;
    private String status;
    private String appliedAt;
}