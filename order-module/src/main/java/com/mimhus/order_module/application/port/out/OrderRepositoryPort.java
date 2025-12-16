package com.mimhus.order_module.application.port.out;

import com.mimhus.order_module.domain.model.Order;
import com.mimhus.order_module.domain.valueobjects.OrderId;

import java.util.Optional;

public interface OrderRepositoryPort {
    Order save(Order order);
    Optional<Order> findById(OrderId orderId);
    void delete(OrderId orderId);
}