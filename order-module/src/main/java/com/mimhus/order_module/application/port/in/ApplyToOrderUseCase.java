package com.mimhus.order_module.application.port.in;

import com.mimhus.order_module.application.dto.command.ApplyToOrderCommand;
import com.mimhus.order_module.application.dto.reponse.ApplicationResponse;

public interface ApplyToOrderUseCase {
    ApplicationResponse applyToOrder(ApplyToOrderCommand command);
}