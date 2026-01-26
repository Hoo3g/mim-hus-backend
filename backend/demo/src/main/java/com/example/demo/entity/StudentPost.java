package com.example.demo.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "student_posts")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentPost {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @ManyToOne
    @JoinColumn(name = "student_id", nullable = false)
    private StudentProfile student;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String description;

    private BigDecimal expectedSalary;
    private String status; // 'active', 'filled', 'expired'

    @CreationTimestamp
    private LocalDateTime createdAt;
}
