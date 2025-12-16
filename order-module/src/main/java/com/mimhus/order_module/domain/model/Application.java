package com.mimhus.order_module.domain.model;

import com.mimhus.order_module.domain.enums.ApplicationStatus;
import com.mimhus.order_module.domain.valueobjects.ApplicationId;
import com.mimhus.order_module.domain.valueobjects.OrderId;
import com.mimhus.shared_kernel.domain.id.UserId;
import lombok.Getter;

import java.time.Instant;
import java.util.Objects;

@Getter
public class Application {

    private ApplicationId id;
    private OrderId orderId;
    private Applicant applicant;
    private String message;
    private ApplicationStatus status;
    private String rejectionReason;
    private Instant appliedAt;
    private Instant reviewedAt;

    private Application(ApplicationId id, OrderId orderId, Applicant applicant, String message) {
        this.id = id;
        this.orderId = orderId;
        this.applicant = applicant;
        this.message = message;
        this.status = ApplicationStatus.PENDING;
        this.appliedAt = Instant.now();
    }

    public Application(ApplicationId id,
                       OrderId orderId,
                       Applicant applicant,
                       String message,
                       ApplicationStatus status,
                       String rejectionReason,
                       Instant appliedAt,
                       Instant reviewedAt) {
        this.id = id;
        this.orderId = orderId;
        this.applicant = applicant;
        this.message = message;
        this.status = status;
        this.rejectionReason = rejectionReason;
        this.appliedAt = appliedAt;
        this.reviewedAt = reviewedAt;
    }

    public static Application create(ApplicationId id, OrderId orderId,
                                     Applicant applicant, String message) {
        validateCreation(applicant, message);
        return new Application(id, orderId, applicant, message);
    }

    public static Application restore (
             ApplicationId id,
             OrderId orderId,
             Applicant applicant,
             String message,
             ApplicationStatus status,
             String rejectionReason,
             Instant appliedAt,
             Instant reviewedAt
    ) {
        return new Application(
                id,
                orderId,
                applicant,
                message,
                status,
                rejectionReason,
                appliedAt,
                reviewedAt);
    }

    private static void validateCreation(Applicant applicant, String message) {
        if (applicant == null) {
            throw new IllegalArgumentException("Applicant cannot be null");
        }
        if (message == null || message.isBlank()) {
            throw new IllegalArgumentException("Application message is required");
        }
        if (message.length() > 1000) {
            throw new IllegalArgumentException("Application message is too long (max 1000 characters)");
        }
    }

    // Approve application
    public void approve() {
        if (this.status != ApplicationStatus.PENDING) {
            throw new IllegalStateException(
                    "Only PENDING applications can be approved. Current status: " + this.status
            );
        }
        this.status = ApplicationStatus.APPROVED;
        this.reviewedAt = Instant.now();
    }

    // Reject application
    public void reject(String reason) {
        if (this.status != ApplicationStatus.PENDING) {
            throw new IllegalStateException(
                    "Only PENDING applications can be rejected. Current status: " + this.status
            );
        }
        if (reason == null || reason.isBlank()) {
            throw new IllegalArgumentException("Rejection reason is required");
        }
        this.status = ApplicationStatus.REJECTED;
        this.rejectionReason = reason;
        this.reviewedAt = Instant.now();
    }

    // Withdraw application
    public void withdraw(UserId withdrawerId) {
        if (!this.applicant.getApplicantId().value().equals(withdrawerId.value())) {
            throw new IllegalArgumentException("Only the applicant can withdraw their application");
        }
        if (this.status != ApplicationStatus.PENDING) {
            throw new IllegalStateException(
                    "Only PENDING applications can be withdrawn. Current status: " + this.status
            );
        }
        this.status = ApplicationStatus.WITHDRAWN;
        this.reviewedAt = Instant.now();
    }

    public boolean isPending() {
        return this.status == ApplicationStatus.PENDING;
    }

    public boolean isApproved() {
        return this.status == ApplicationStatus.APPROVED;
    }

    public boolean isRejected() {
        return this.status == ApplicationStatus.REJECTED;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Application that)) return false;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
