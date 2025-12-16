package com.mimhus.order_module.application.dto.command;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RejectApplicationCommand {
    private String orderId;
    private String applicationId;
    private String rejecterId;
    private String reason;
}