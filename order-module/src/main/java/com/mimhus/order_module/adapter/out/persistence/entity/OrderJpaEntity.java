package com.mimhus.order_module.adapter.out.persistence.entity;

import com.mimhus.order_module.adapter.out.persistence.enums.OrderStatusJpa;
import com.mimhus.order_module.adapter.out.persistence.enums.OrderTypeJpa;
import com.mimhus.order_module.adapter.out.persistence.enums.PosterTypeJpa;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Setter
@Getter
@Entity
@Table(name = "orders")
public class OrderJpaEntity {

    @Id
    private String id;
    
    @Column(name = "poster_id", nullable = false)
    private String posterId;
    
    @Column(name = "poster_type", nullable = false)
    @Enumerated(EnumType.STRING)
    private PosterTypeJpa posterType;
    
    @Column(name = "poster_name")
    private String posterName;
    
    @Column(name = "order_type", nullable = false)
    @Enumerated(EnumType.STRING)
    private OrderTypeJpa orderType;
    
    @Column(nullable = false)
    private String title;
    
    @Column(length = 2000)
    private String description;
    
    @ElementCollection
    @CollectionTable(name = "order_subjects", joinColumns = @JoinColumn(name = "order_id"))
    @Column(name = "subject")
    private List<String> subjects = new ArrayList<>();
    
    @Column(name = "grade_level")
    private String gradeLevel;
    
    private String location;
    private String schedule;
    
    @Column(name = "hourly_rate")
    private BigDecimal hourlyRate;
    
    @Column(name = "contact_info")
    private String contactInfo;
    
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private OrderStatusJpa status;
    
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ApplicationJpaEntity> applications = new ArrayList<>();
    
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
    
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @PrePersist
    protected void onCreate() {
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = Instant.now();
    }

}