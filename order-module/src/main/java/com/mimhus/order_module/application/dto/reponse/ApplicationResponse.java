package com.mimhus.order_module.application.dto.reponse;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ApplicationResponse {
    private String applicationId;
    private String orderId;
    private String status;
    private String appliedAt;
}