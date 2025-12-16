// infrastructure/persistence/entity/StudentGradeEntity.java
package com.mimhus.user_module.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "student_grades", schema = "data")
@IdClass(StudentGradeEntity.StudentGradeId.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentGradeEntity {
    
    @Id
    @Column(name = "student_id", columnDefinition = "uuid")
    private UUID studentId;
    
    @Id
    @Column(name = "grade_id", columnDefinition = "uuid")
    private UUID gradeId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", insertable = false, updatable = false)
    private StudentEntity student;
    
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
    public static class StudentGradeId implements Serializable {
        private UUID studentId;
        private UUID gradeId;
    }
}