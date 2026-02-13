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
@Table(name = "visitors")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Visitor {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(updatable = false, nullable = false)
    private UUID id;

    @Column(name = "full_name", nullable = false, length = 100)
    private String fullName;

    @Column(length = 100)
    private String email;

    @Column(nullable = false, length = 20)
    private String phone;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tenant_id", nullable = false)
    private Tenant tenant;

    @Column(name = "tenant_id", insertable = false, updatable = false)
    private UUID tenantId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "host_id")
    private User host;

    @Column(name = "host_id", insertable = false, updatable = false)
    private UUID hostId;

    @Column(name = "visit_date", nullable = false)
    private LocalDate visitDate;

    @Column(name = "valid_until", nullable = false)
    private LocalDateTime validUntil;

    @Column(length = 255)
    private String purpose;

    @Enumerated(EnumType.STRING)
    @Column(name = "face_enrollment_status", length = 20)
    @Builder.Default
    private FaceEnrollmentStatus faceEnrollmentStatus = FaceEnrollmentStatus.PENDING;

    @Column(name = "face_embedding_id", length = 100)
    private String faceEmbeddingId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private VisitorStatus status = VisitorStatus.PENDING;

    @Column(name = "enrollment_link", length = 255)
    private String enrollmentLink;

    @Column(name = "enrollment_link_expires_at")
    private LocalDateTime enrollmentLinkExpiresAt;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private User createdBy;

    @Column(name = "created_by", insertable = false, updatable = false)
    private UUID createdById;

    public enum FaceEnrollmentStatus {
        PENDING,
        IN_PROGRESS,
        COMPLETED,
        FAILED
    }

    public enum VisitorStatus {
        PENDING,
        APPROVED,
        REJECTED,
        CHECKED_IN,
        CHECKED_OUT,
        EXPIRED
    }
}
