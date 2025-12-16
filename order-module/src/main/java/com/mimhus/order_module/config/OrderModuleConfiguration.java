package com.mimhus.order_module.config;

import com.mimhus.order_module.application.port.out.NotificationPort;
import com.mimhus.order_module.application.port.out.OrderRepositoryPort;
import com.mimhus.order_module.application.service.OrderApplicationService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OrderModuleConfiguration {
    
    @Bean
    public OrderApplicationService orderApplicationService(
            OrderRepositoryPort orderRepository,
            NotificationPort notificationPort) {
        
        return new OrderApplicationService(
            orderRepository,
            notificationPort
        );
    }
}
