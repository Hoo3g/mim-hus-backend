package com.mimhus.order_module.application.mapper;

import com.mimhus.order_module.application.dto.reponse.ApplicationResponse;
import com.mimhus.order_module.domain.model.Application;
import org.springframework.stereotype.Component;

@Component
public class ApplicationMapper {

    public ApplicationResponse toResponse(Application application) {
        return ApplicationResponse.builder()
                .applicationId(application.getId().getValue().toString())
                .orderId(application.getOrderId().toString())
                .status(application.getStatus().name())
                .appliedAt(application.getAppliedAt().toString())
                .build();
    }
}
