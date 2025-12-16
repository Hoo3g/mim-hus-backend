package com.mimhus.order_module.application.service;

import com.mimhus.order_module.application.dto.command.ApplyToOrderCommand;
import com.mimhus.order_module.application.dto.command.ApproveApplicationCommand;
import com.mimhus.order_module.application.dto.command.CreateOrderCommand;
import com.mimhus.order_module.application.dto.command.RejectApplicationCommand;
import com.mimhus.order_module.application.dto.reponse.*;
import com.mimhus.order_module.application.port.in.*;
import com.mimhus.order_module.application.port.out.NotificationPort;
import com.mimhus.order_module.application.port.out.OrderRepositoryPort;
import com.mimhus.order_module.domain.enums.ApplicantType;
import com.mimhus.order_module.domain.enums.OrderType;
import com.mimhus.order_module.domain.enums.PosterType;
import com.mimhus.order_module.domain.model.*;
import com.mimhus.order_module.domain.valueobjects.ApplicationId;
import com.mimhus.order_module.domain.valueobjects.OrderId;
import com.mimhus.shared_kernel.domain.id.UserId;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Transactional
public class OrderApplicationService implements
        CreateOrderUseCase,
        ApplyToOrderUseCase,
        ApproveApplicationUseCase,
        RejectApplicationUseCase,
        GetOrderDetailsUseCase {

    private final OrderRepositoryPort orderRepository;
    private final NotificationPort notificationPort;

    public OrderApplicationService(OrderRepositoryPort orderRepository, NotificationPort notificationPort) {
        this.orderRepository = orderRepository;
        this.notificationPort = notificationPort;
    }

    @Override
    @Transactional
    public ApplicationResponse applyToOrder(ApplyToOrderCommand command) {

        Order order = orderRepository.findById(OrderId.of(UUID.fromString(command.getOrderId())))
                .orElseThrow(() -> new IllegalArgumentException("Order not found"));

        Applicant applicant = Applicant.of(
                UserId.of(command.getApplicantId()),
                ApplicantType.valueOf(command.getApplicantType()),
                command.getApplicantName()
        );

        Application application = order.applyToOrder(
                ApplicationId.generate(),
                applicant,
                command.getMessage()
        );

        Order savedOrder = orderRepository.save(order);

        Map<String, String> variables = Map.of(
                "applicantName", applicant.getName()
        );

        notificationPort.notifyApplicationSubmitted(
                application.getId().getValue().toString(),
                order.getId().toString(),
                order.getPoster().getPosterId().value(),
                variables
        );

        return new ApplicationResponse(
                application.getId().getValue().toString(),
                order.getId().toString(),
                application.getStatus().name(),
                application.getAppliedAt().toString()
        );
    }

    @Override
    public void approveApplication(ApproveApplicationCommand command) {
        Order order = orderRepository.findById(OrderId.of(UUID.fromString(command.getOrderId())))
                .orElseThrow(() -> new IllegalArgumentException("Order not found"));

        order.approveApplication(
                ApplicationId.of(UUID.fromString(command.getApplicationId())),
                command.getApproverId());

        Order savedOrder = orderRepository.save(order);

        savedOrder.clearDomainEvents();

        Application approvedApp = order.getApplications().stream()
                .filter(app -> app.getId().getValue().toString().equals(command.getApplicationId()))
                .findFirst()
                .orElseThrow();

        Map<String, String> variables = Map.of(
                "subject", savedOrder.getOrderDetail().getSubjects().toString(),
                "location", savedOrder.getOrderDetail().getLocation(),
                "title", savedOrder.getOrderDetail().getTitle()
        );
        notificationPort.notifyApplicationApproved(
                approvedApp.getId().getValue().toString(),
                approvedApp.getApplicant().getApplicantId().value(),
                variables
        );
    }

    @Override
    @Transactional
    public OrderResponse createOrder(CreateOrderCommand command) {
        Poster poster = Poster.of(
                UserId.of(command.getPosterId()),
                PosterType.valueOf(command.getPosterType()),
                command.getPosterName()
        );

        OrderType orderType = OrderType.valueOf(command.getOrderType());
        OrderDetails orderDetail = OrderDetails.builder()
                .title(command.getTitle())
                .contactInfo(command.getContactInfo())
                .description(command.getDescription())
                .gradeLevel(command.getGradeLevel())
                .hourlyRate(command.getHourlyRate())
                .subjects(command.getSubjects())
                .location(command.getLocation())
                .schedule(command.getSchedule())
                .build();

        Order order = Order.create(poster, orderType, orderDetail);

        Order savedOrder = orderRepository.save(order);

        TransactionSynchronizationManager.registerSynchronization(
                new TransactionSynchronization() {
                    @Override
                    public void afterCommit() {
                        Map<String, String> variables = Map.of(
                                "orderId", savedOrder.getId().toString(),
                                "title", savedOrder.getOrderDetail().getTitle(),
                                "subjects", String.join(", ", savedOrder.getOrderDetail().getSubjects()),
                                "grade", savedOrder.getOrderDetail().getGradeLevel(),
                                "fee", savedOrder.getOrderDetail().getHourlyRate().toString(),
                                "location", savedOrder.getOrderDetail().getLocation(),
                                "schedule", savedOrder.getOrderDetail().getSchedule()
                        );

                        notificationPort.notifyOrderCreated(
                                savedOrder.getPoster().getPosterId().value(),
                                savedOrder.getPoster().getName(),
                                variables
                        );
                    }
                }
        );
        return OrderResponse.builder()
                .orderId(savedOrder.getId().toString())
                .status(savedOrder.getOrderStatus().toString())
                .createdAt(savedOrder.getCreatedAt().toString())
                .build();
    }

    @Override
    public OrderDetailsResponse getOrderDetails(String orderId) {
        Order order = orderRepository.findById(OrderId.of(UUID.fromString(orderId)))
                .orElseThrow(() -> new IllegalArgumentException("Order not found"));

        PosterInfo posterInfo = new PosterInfo(
                order.getPoster().getPosterId().value(),
                order.getPoster().getName(),
                order.getPoster().getType().name()
        );

        var applications = order.getApplications().stream()
                .map(app -> new ApplicationInfo(
                        app.getId().getValue().toString(),
                        app.getApplicant().getApplicantId().value(),
                        app.getApplicant().getName(),
                        app.getMessage(),
                        app.getStatus().name(),
                        app.getAppliedAt().toString()
                ))
                .collect(Collectors.toList());

        return new OrderDetailsResponse(
                order.getId().toString(),
                posterInfo,
                order.getOrderType().name(),
                order.getOrderDetail().getTitle(),
                order.getOrderDetail().getDescription(),
                order.getOrderDetail().getSubjects(),
                order.getOrderDetail().getGradeLevel(),
                order.getOrderDetail().getLocation(),
                order.getOrderDetail().getSchedule(),
                order.getOrderDetail().getHourlyRate(),
                order.getOrderStatus().name(),
                applications,
                order.getCreatedAt().toString()
        );
    }

    @Override
    public void rejectApplication(RejectApplicationCommand command) {
        Order order = orderRepository.findById(OrderId.of(UUID.fromString(command.getOrderId())))
                .orElseThrow(() -> new IllegalArgumentException("Order not found"));

        order.rejectApplication(
                ApplicationId.of(UUID.fromString(command.getApplicationId())),
                command.getRejecterId(),
                command.getReason()
        );

        Order savedOrder = orderRepository.save(order);

        Application rejectedApp = order.getApplications().stream()
                .filter(app -> app.getId().getValue().toString().equals(command.getApplicationId()))
                .findFirst()
                .orElseThrow();
        Map<String, String> variables = Map.of(
                "reason", command.getReason()
        );

        notificationPort.notifyApplicationRejected(
                rejectedApp.getId().getValue().toString(),
                rejectedApp.getApplicant().getApplicantId().value(),
                command.getReason(),
                variables

        );
    }
}
