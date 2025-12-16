package com.mimhus.notification_module.composer.adapter.out.persistence;

import com.mimhus.notification_module.composer.enums.PolicyType;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "notification_templates", schema = "data",
        uniqueConstraints = @UniqueConstraint(columnNames = {"type", "channel"}))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TemplateEntity {

    @Id
    @Column(length = 36, nullable = false)
    private String id;

    @Enumerated(EnumType.STRING)
    @Column(length = 50, nullable = false)
    private PolicyType type; // mapping với `type VARCHAR(50)`

    @Column(length = 20, nullable = false)
    private String channel;

    @Column(name = "subject_template", columnDefinition = "TEXT")
    private String subjectTemplate;

    @Column(name = "body_template", columnDefinition = "TEXT", nullable = false)
    private String bodyTemplate;

    /**
     * Lưu danh sách biến động trong JSONB
     * Ví dụ: {"otpCode":"", "expiryMinutes":""}
     */
    @Column(name = "required_variables", columnDefinition = "jsonb")
    private String requiredVariablesJson;

    @Column(nullable = false)
    private Boolean active = true;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    @PrePersist
    public void prePersist() {
        if (this.id == null) {
            this.id = UUID.randomUUID().toString();
        }
        if (this.createdAt == null) {
            this.createdAt = Instant.now();
        }
        this.updatedAt = Instant.now();
    }

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = Instant.now();
    }
}
