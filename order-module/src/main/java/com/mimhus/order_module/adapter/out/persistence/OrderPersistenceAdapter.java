package com.mimhus.order_module.adapter.out.persistence;

import com.mimhus.order_module.adapter.out.persistence.entity.OrderJpaEntity;
import com.mimhus.order_module.adapter.out.persistence.mapper.OrderPersistenceMapper;
import com.mimhus.order_module.application.port.out.OrderRepositoryPort;
import com.mimhus.order_module.domain.model.Order;
import com.mimhus.order_module.domain.valueobjects.OrderId;
import org.springframework.stereotype.Component;
import java.util.Optional;

@Component
public class OrderPersistenceAdapter implements OrderRepositoryPort {
    
    private final OrderJpaRepository jpaRepository;
    private final OrderPersistenceMapper mapper;
    
    public OrderPersistenceAdapter(OrderJpaRepository jpaRepository,
                                   OrderPersistenceMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }
    
    @Override
    public Order save(Order order) {
        OrderJpaEntity entity = mapper.toJpaEntity(order);
        OrderJpaEntity savedEntity = jpaRepository.save(entity);
        return mapper.toDomainModel(savedEntity);
    }
    
    @Override
    public Optional<Order> findById(OrderId orderId) {
        return jpaRepository.findById(String.valueOf(orderId))
            .map(mapper::toDomainModel);
    }
    
    @Override
    public void delete(OrderId orderId) {
        jpaRepository.deleteById(orderId.toString());
    }
}
