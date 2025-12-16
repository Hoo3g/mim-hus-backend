package com.mimhus.order_module.adapter.out.persistence.mapper;

import com.mimhus.order_module.adapter.out.persistence.entity.ApplicationJpaEntity;
import com.mimhus.order_module.adapter.out.persistence.entity.OrderJpaEntity;
import com.mimhus.order_module.adapter.out.persistence.enums.*;
import com.mimhus.order_module.domain.enums.*;
import com.mimhus.order_module.domain.model.*;
import com.mimhus.order_module.domain.valueobjects.ApplicationId;
import com.mimhus.order_module.domain.valueobjects.OrderId;
import com.mimhus.shared_kernel.domain.id.UserId;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
public class OrderPersistenceMapper {
    
    public OrderJpaEntity toJpaEntity(Order order) {
        OrderJpaEntity entity = new OrderJpaEntity();
        entity.setId(order.getId().toString());
        entity.setPosterId(String.valueOf(order.getPoster().getPosterId().value()));
        entity.setPosterType(mapPosterType(order.getPoster().getType()));
        entity.setPosterName(order.getPoster().getName());
        entity.setOrderType(mapOrderType(order.getOrderType()));
        entity.setTitle(order.getOrderDetail().getTitle());
        entity.setDescription(order.getOrderDetail().getDescription());
        entity.setSubjects(order.getOrderDetail().getSubjects());
        entity.setGradeLevel(order.getOrderDetail().getGradeLevel());
        entity.setLocation(order.getOrderDetail().getLocation());
        entity.setSchedule(order.getOrderDetail().getSchedule());
        entity.setHourlyRate(order.getOrderDetail().getHourlyRate());
        entity.setContactInfo(order.getOrderDetail().getContactInfo());
        entity.setStatus(mapOrderStatus(order.getOrderStatus()));
        entity.setCreatedAt(order.getCreatedAt());
        entity.setUpdatedAt(order.getUpdatedAt());
        
        // Map applications
        var applicationEntities = order.getApplications().stream()
            .map(app -> toApplicationJpaEntity(app, entity))
            .collect(Collectors.toList());
        entity.setApplications(applicationEntities);
        
        return entity;
    }
    
    public Order toDomainModel(OrderJpaEntity entity) {
        Poster poster = Poster.of(
            UserId.of(entity.getPosterId()),
            mapPosterType(entity.getPosterType()),
            entity.getPosterName()
        );
        
        OrderType orderType = mapOrderType(entity.getOrderType());
        OrderStatus orderStatus = mapOrderStatus(entity.getStatus());
        List<Application> applications = entity.getApplications().stream()
                .map(this::mapApplication)
                .toList();

        OrderDetails details = OrderDetails.builder()
            .title(entity.getTitle())
            .description(entity.getDescription())
            .subjects(entity.getSubjects())
            .gradeLevel(entity.getGradeLevel())
            .location(entity.getLocation())
            .schedule(entity.getSchedule())
            .hourlyRate(entity.getHourlyRate())
            .contactInfo(entity.getContactInfo())
            .build();
        
        return Order.restore(
                OrderId.of(UUID.fromString(entity.getId())),
                poster,
                orderType,
                details,
                orderStatus,
                applications,
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }

    private ApplicationJpaEntity toApplicationJpaEntity(Application app, OrderJpaEntity orderEntity) {
        ApplicationJpaEntity entity = new ApplicationJpaEntity();
        entity.setId(String.valueOf(app.getId().getValue().toString()));
        entity.setOrder(orderEntity);
        entity.setApplicantId(String.valueOf(app.getApplicant().getApplicantId()));
        entity.setApplicantType(mapApplicantType(app.getApplicant().getType()));
        entity.setApplicantName(app.getApplicant().getName());
        entity.setMessage(app.getMessage());
        entity.setStatus(mapApplicationStatus(app.getStatus()));
        entity.setRejectionReason(app.getRejectionReason());
        entity.setAppliedAt(app.getAppliedAt());
        entity.setReviewedAt(app.getReviewedAt());
        return entity;
    }
    
    // Mapping methods
    private PosterTypeJpa mapPosterType(PosterType type) {
        return PosterTypeJpa.valueOf(type.name());
    }
    
    private PosterType mapPosterType(PosterTypeJpa type) {
        return PosterType.valueOf(type.name());
    }
    
    private OrderTypeJpa mapOrderType(OrderType type) {
        return OrderTypeJpa.valueOf(type.name());
    }
    
    private OrderType mapOrderType(OrderTypeJpa type) {
        return OrderType.valueOf(type.name());
    }
    
    private OrderStatusJpa mapOrderStatus(OrderStatus status) {
        return OrderStatusJpa.valueOf(status.name());
    }

    private OrderStatus mapOrderStatus(OrderStatusJpa statusJpa) {
        return OrderStatus.valueOf(statusJpa.name());
    }

    private Application mapApplication(ApplicationJpaEntity entity) {
        Applicant applicant = Applicant.of(UserId.of(entity.getApplicantId()),
                ApplicantType.valueOf(entity.getApplicantType().name()),
                entity.getApplicantName());

        return new Application(
                ApplicationId.of(UUID.fromString(entity.getId())),
                OrderId.of(UUID.fromString(entity.getOrder().getId())),
                applicant,
                entity.getMessage(),
                ApplicationStatus.valueOf(entity.getStatus().name()),
                entity.getRejectionReason(),
                entity.getAppliedAt(),
                entity.getReviewedAt()
        );
    }
    
    private ApplicantTypeJpa mapApplicantType(ApplicantType type) {
        return ApplicantTypeJpa.valueOf(type.name());
    }
    
    private ApplicationStatusJpa mapApplicationStatus(ApplicationStatus status) {
        return ApplicationStatusJpa.valueOf(status.name());
    }
}