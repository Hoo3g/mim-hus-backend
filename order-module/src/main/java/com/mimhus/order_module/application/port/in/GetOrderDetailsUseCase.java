package com.mimhus.order_module.application.port.in;

import com.mimhus.order_module.application.dto.reponse.OrderDetailsResponse;

public interface GetOrderDetailsUseCase {
    OrderDetailsResponse getOrderDetails(String orderId);
}