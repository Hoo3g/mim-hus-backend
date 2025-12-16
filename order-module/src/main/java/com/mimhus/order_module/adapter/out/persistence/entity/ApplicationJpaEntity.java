package com.mimhus.order_module.adapter.out.persistence.entity;

import com.mimhus.order_module.adapter.out.persistence.enums.ApplicantTypeJpa;
import com.mimhus.order_module.adapter.out.persistence.enums.ApplicationStatusJpa;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Setter
@Getter
@Entity
@Table(name = "applications")
public class ApplicationJpaEntity {

    @Id
    private String id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private OrderJpaEntity order;
    
    @Column(name = "applicant_id", nullable = false)
    private String applicantId;
    
    @Column(name = "applicant_type", nullable = false)
    @Enumerated(EnumType.STRING)
    private ApplicantTypeJpa applicantType;
    
    @Column(name = "applicant_name")
    private String applicantName;
    
    @Column(length = 1000, nullable = false)
    private String message;
    
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private ApplicationStatusJpa status;
    
    @Column(name = "rejection_reason")
    private String rejectionReason;
    
    @Column(name = "applied_at", nullable = false)
    private Instant appliedAt;
    
    @Column(name = "reviewed_at")
    private Instant reviewedAt;

}