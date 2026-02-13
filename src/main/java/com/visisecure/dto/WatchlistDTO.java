package com.visisecure.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

public class WatchlistDTO {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreateRequest {
        @NotBlank(message = "Full name is required")
        private String fullName;

        @NotBlank(message = "Reason is required")
        private String reason;

        @NotBlank(message = "Risk level is required")
        private String riskLevel;

        private String faceEmbeddingId;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UpdateRequest {
        private String fullName;
        private String reason;
        private String riskLevel;
        private String faceEmbeddingId;
        private Boolean isActive;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {
        private UUID watchlistId;
        private UUID tenantId;
        private String tenantName;
        private String fullName;
        private String reason;
        private String riskLevel;
        private String faceEmbeddingId;
        private Boolean isActive;
        private UUID createdById;
        private String createdByName;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StatisticsResponse {
        private long totalEntries;
        private long activeEntries;
        private long inactiveEntries;
        private long criticalRisk;
        private long highRisk;
        private long mediumRisk;
        private long lowRisk;
    }
}
