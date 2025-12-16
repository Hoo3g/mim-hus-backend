// infrastructure/persistence/entity/StudentSubjectEntity.java
package com.mimhus.user_module.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "student_subjects", schema = "data")
@IdClass(StudentSubjectEntity.StudentSubjectId.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentSubjectEntity {
    
    @Id
    @Column(name = "student_id", columnDefinition = "uuid")
    private UUID studentId;
    
    @Id
    @Column(name = "subject_id", columnDefinition = "uuid")
    private UUID subjectId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", insertable = false, updatable = false)
    private StudentEntity student;

    @Column(name = "proficiency_level", length = 50)
    private String proficiencyLevel;  // BASIC, INTERMEDIATE, ADVANCED, EXPERT
    
    @Column(name = "years_of_experience")
    private Integer yearsOfExperience;
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
    }
    
    // Composite Key
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @EqualsAndHashCode
    public static class StudentSubjectId implements Serializable {
        private UUID studentId;
        private UUID subjectId;
    }
}