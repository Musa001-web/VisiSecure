package com.visisecure.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "staff")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Staff {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(updatable = false, nullable = false)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(name = "user_id", insertable = false, updatable = false)
    private UUID userId;

    @Column(name = "employee_id", unique = true)
    private String employeeId;

    @Column(length = 100)
    private String department;

    @Column(length = 100)
    private String position;

    @Column(name = "tenant_id")
    private UUID tenantId;

    @Column(name = "hire_date")
    private LocalDate hireDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "face_enrollment_status", length = 20)
    @Builder.Default
    private FaceEnrollmentStatus faceEnrollmentStatus = FaceEnrollmentStatus.PENDING;

    @Column(name = "face_embedding_id", length = 100)
    private String faceEmbeddingId;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public enum FaceEnrollmentStatus {
        PENDING,
        IN_PROGRESS,
        COMPLETED,
        FAILED
    }
}
