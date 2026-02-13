package com.visisecure.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public class VisitorDTO {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreateRequest {
        @NotBlank(message = "Full name is required")
        private String fullName;

        private String email;

        @NotBlank(message = "Phone is required")
        private String phone;

        @NotNull(message = "Host ID is required")
        private UUID hostId;

        @NotNull(message = "Visit date is required")
        private LocalDate visitDate;

        @NotNull(message = "Valid until date is required")
        private LocalDateTime validUntil;

        private String purpose;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UpdateRequest {
        private String fullName;
        private String email;
        private String phone;
        private LocalDate visitDate;
        private LocalDateTime validUntil;
        private String purpose;
        private String status;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {
        private UUID visitorId;
        private String fullName;
        private String email;
        private String phone;
        private UUID tenantId;
        private String tenantName;
        private UUID hostId;
        private String hostName;
        private LocalDate visitDate;
        private LocalDateTime validUntil;
        private String purpose;
        private String faceEnrollmentStatus;
        private String status;
        private String enrollmentLink;
        private LocalDateTime enrollmentLinkExpiresAt;
        private LocalDateTime createdAt;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CheckInRequest {
        private UUID visitorId;
        private String notes;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class EnrollmentResponse {
        private UUID visitorId;
        private String fullName;
        private String enrollmentLink;
        private LocalDateTime linkExpiresAt;
        private String message;
    }
}
