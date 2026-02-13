package com.visisecure.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.UUID;

public class StaffDTO {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreateRequest {
        @NotBlank(message = "Full name is required")
        private String fullName;

        @NotBlank(message = "Email is required")
        private String email;

        @NotBlank(message = "Password is required")
        private String password;

        @NotBlank(message = "Phone is required")
        private String phone;

        private String employeeId;

        private String department;

        private String position;

        private LocalDate hireDate;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UpdateRequest {
        private String fullName;
        private String phone;
        private String employeeId;
        private String department;
        private String position;
        private String faceEnrollmentStatus;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {
        private UUID staffId;
        private UUID userId;
        private String fullName;
        private String email;
        private String phone;
        private String role;
        private String employeeId;
        private String department;
        private String position;
        private LocalDate hireDate;
        private String faceEnrollmentStatus;
        private String faceEmbeddingId;
        private String status;
        private UUID tenantId;
        private String tenantName;
    }
}
