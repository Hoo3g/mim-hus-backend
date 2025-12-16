package com.mimhus.order_module.application.port.in;

import com.mimhus.order_module.application.dto.command.CreateOrderCommand;
import com.mimhus.order_module.application.dto.reponse.OrderResponse;

public interface CreateOrderUseCase {
    OrderResponse createOrder(CreateOrderCommand command);
}
