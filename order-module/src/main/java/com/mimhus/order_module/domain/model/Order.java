package com.mimhus.order_module.domain.model;

import com.mimhus.order_module.domain.enums.OrderStatus;
import com.mimhus.order_module.domain.enums.OrderType;
import com.mimhus.order_module.domain.event.ApplicationApprovedEvent;
import com.mimhus.order_module.domain.event.ApplicationRejectedEvent;
import com.mimhus.order_module.domain.event.ApplicationSubmittedEvent;
import com.mimhus.order_module.domain.event.OrderCreatedEvent;
import com.mimhus.order_module.domain.valueobjects.ApplicationId;
import com.mimhus.order_module.domain.valueobjects.OrderId;
import com.mimhus.shared_kernel.domain.event.DomainEvent;
import lombok.Getter;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Getter
public class Order {
    private final OrderId id;
    private final Poster poster;
    private final OrderType orderType;
    private final OrderDetails orderDetail;
    private OrderStatus orderStatus;
    private final List<Application> applications;
    private List<DomainEvent> domainEvents;
    private final Instant createdAt;
    private Instant updatedAt;

    private Order(OrderId id,
                 Poster poster,
                 OrderType orderType,
                 OrderDetails orderDetail,
                 List<Application> applications,
                 OrderStatus orderStatus,
                 Instant createdAt,
                 Instant updatedAt) {

        this.id = id;
        this.poster = poster;
        this.orderType = orderType;
        this.orderDetail = orderDetail;
        this.applications = applications;
        this.orderStatus = orderStatus;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    private Order (
            Poster posterId,
            OrderType orderType,
            OrderDetails orderDetail
    ) {
        this.id = OrderId.generate();
        this.poster = posterId;
        this.orderType = orderType;
        this.orderDetail = orderDetail;
        this.orderStatus = OrderStatus.OPEN;
        this.applications = new ArrayList<>();
        this.domainEvents = new ArrayList<>();
        this.createdAt = Instant.now();
        this.updatedAt = this.createdAt;
    }

    public static Order create(Poster poster, OrderType type, OrderDetails details) {
        validateOrderCreation(poster, type);

        Order order = new Order(poster, type, details);
        order.addDomainEvent(new OrderCreatedEvent(
                order.getId().toString(),
                order.getPoster().getPosterId().value(),
                order.getPoster().getType().name(),
                order.getOrderType().name(),
                order.getOrderDetail().getTitle()
        ));

        return order;
    }

    public static Order restore(
            OrderId id,
            Poster poster,
            OrderType type,
            OrderDetails details,
            OrderStatus status,
            List<Application> applications,
            Instant createdAt,
            Instant updatedAt) {

        List<Application> safeApplications =
                (applications == null) ? new ArrayList<>() : new ArrayList<>(applications);

        Order order = new Order(id, poster, type, details, safeApplications, status, createdAt, updatedAt);

        order.domainEvents = new ArrayList<>();

        return order;
    }

    public Application applyToOrder (ApplicationId applicationId,
                                     Applicant applicant,
                                     String message) {

        validateApplicationSubmission(applicant);

        Application application = Application.create(
                applicationId,
                this.id,
                applicant,
                message
        );

        this.applications.add(application);
        this.updatedAt = Instant.now();

        addDomainEvent(new ApplicationSubmittedEvent(
                application.getId(),
                this.id.toString(),
                applicant.getApplicantId(),
                applicant.getType().name()
        ));

        return application;
    }

    public void approveApplication(ApplicationId applicationId, String approverId) {
        if (!this.poster.getPosterId().value().equals(approverId)) {
            throw new IllegalArgumentException("Only the poster can approve application");
        }
        if (this.orderStatus != OrderStatus.OPEN) {
            throw new IllegalArgumentException("Cannot approve applications for closed or cancelled orders");
        }

        Application application = findApplication(applicationId)
                .orElseThrow(() -> new IllegalArgumentException("Cannot find application"));

        application.approve();
        this.orderStatus = OrderStatus.CLOSED;
        this.updatedAt = Instant.now();

        addDomainEvent(new ApplicationApprovedEvent(
                this.id.toString(),
                application.getId().getValue().toString(),
                application.getApplicant().getApplicantId().toString(),
                approverId
        ));
    }

    public void rejectApplication (ApplicationId applicationId, String rejecterId, String reason) {
        if (!this.poster.getPosterId().value().equals(rejecterId)) {
            throw new IllegalArgumentException("Only the poster can reject application");
        }

        Application application = findApplication(applicationId)
                .orElseThrow(() -> new IllegalArgumentException("Application not found"));

        application.reject(reason);
        this.updatedAt = Instant.now();

        addDomainEvent(new ApplicationRejectedEvent(
                this.id.toString(),
                application.getId().getValue().toString(),
                application.getApplicant().getApplicantId().value(),
                rejecterId,
                reason
        ));
    }

    public void cancel(String cancellerId) {
        if (!this.poster.getPosterId().value().equals(cancellerId)) {
            throw new IllegalArgumentException("Only the poster can cancel the order");
        }

        if (this.orderStatus == OrderStatus.CLOSED) {
            throw new IllegalStateException("Cannot cancel a closed order");
        }

        this.orderStatus = OrderStatus.CANCELLED;
        this.updatedAt = Instant.now();
    }

    public void clearDomainEvents() {
        this.domainEvents.clear();
    }

    private static void validateOrderCreation(Poster poster, OrderType type) {
        if (poster.isTypeStudent() && type != OrderType.FIND_STUDENT) {
            throw new IllegalArgumentException("Student cannot create FIND_STUDENT orders");
        }

        if (poster.isTypeCompany() && type != OrderType.FIND_STUDENT) {
            throw new IllegalArgumentException("Company cannot create FIND_STUDENT orders");
        }
    }

    private void validateApplicationSubmission(Applicant applicant) {
        if (this.orderStatus != OrderStatus.OPEN) {
            throw new IllegalArgumentException("Cannot apply to a closed or cancelled order");
        }
        if (this.poster.getPosterId().equals(applicant.getApplicantId())) {
            throw new IllegalArgumentException("Poster cannot apply to own order");
        }

        boolean alreadyApplied = applications.stream()
                .anyMatch(apply -> apply.getApplicant().
                        getApplicantId().equals(applicant.getApplicantId()));

        if (alreadyApplied) {
            throw new IllegalArgumentException("Applicant has already applied to this order");
        }
        if (this.orderType == OrderType.FIND_STUDENT && !applicant.isTypeStudent()) {
            throw new IllegalArgumentException("Only students can apply to FIND_STUDENT order");
        }
        if (this.orderType == OrderType.FIND_STUDENT && !applicant.isTypeCompany()) {
            throw new IllegalArgumentException("Only companys can apply to FIND_STUDENT");
        }
    }

    // Helper methods
    private Optional<Application> findApplication(ApplicationId applicationId) {
        return applications.stream()
                .filter(app -> app.getId().equals(applicationId))
                .findFirst();
    }

    private void addDomainEvent(DomainEvent event) {
        this.domainEvents.add(event);
    }
}
