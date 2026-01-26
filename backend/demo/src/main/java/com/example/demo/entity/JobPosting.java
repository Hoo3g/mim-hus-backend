package com.example.demo.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "job_postings")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobPosting {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @ManyToOne
    @JoinColumn(name = "company_id", nullable = false)
    private CompanyProfile company;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String description;

    private String jobCategory;
    private String jobType;
    private String workMode;
    private BigDecimal salary;
    private String location;

    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(name = "requirements", columnDefinition = "text[]")
    private List<String> requirements;
    
    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(name = "benefits", columnDefinition = "text[]")
    private List<String> benefits;

    private String status; // 'active', 'filled', 'expired'

    @CreationTimestamp
    private LocalDateTime postedDate;
}
