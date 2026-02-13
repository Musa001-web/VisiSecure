package com.visisecure.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

public class AlertDTO {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreateRequest {
        @NotNull(message = "Event log ID is required")
        private UUID eventLogId;

        @NotBlank(message = "Alert type is required")
        private String alertType;

        @NotBlank(message = "Severity is required")
        private String severity;

        @NotBlank(message = "Message is required")
        private String message;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UpdateRequest {
        private String severity;
        private String message;
        private String status;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AcknowledgeRequest {
        private String notes;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ResolveRequest {
        private String resolution;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {
        private UUID alertId;
        private UUID tenantId;
        private String tenantName;
        private UUID eventLogId;
        private String alertType;
        private String severity;
        private String message;
        private String status;
        private UUID acknowledgedById;
        private String acknowledgedByName;
        private LocalDateTime acknowledgedAt;
        private UUID resolvedById;
        private String resolvedByName;
        private LocalDateTime resolvedAt;
        private LocalDateTime createdAt;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StatisticsResponse {
        private long totalAlerts;
        private long openAlerts;
        private long acknowledgedAlerts;
        private long resolvedAlerts;
        private long criticalAlerts;
        private long highAlerts;
        private long mediumAlerts;
        private long lowAlerts;
    }
}
