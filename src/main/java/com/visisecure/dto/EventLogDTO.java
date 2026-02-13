package com.visisecure.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public class EventLogDTO {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreateRequest {
        private UUID cameraId;
        private UUID personId;
        private String personType;
        private String snapshotPath;
        private String snapshotUrl;
        private String status;
        private BigDecimal confidenceScore;
        private LocalDateTime eventTime;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {
        private UUID eventId;
        private UUID cameraId;
        private String cameraName;
        private UUID tenantId;
        private String tenantName;
        private UUID personId;
        private String personType;
        private String personName;
        private String snapshotPath;
        private String snapshotUrl;
        private String status;
        private BigDecimal confidenceScore;
        private LocalDateTime eventTime;
        private LocalDateTime createdAt;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SearchRequest {
        private UUID cameraId;
        private String personType;
        private String status;
        private LocalDateTime startTime;
        private LocalDateTime endTime;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StatisticsResponse {
        private long totalEvents;
        private long recognizedCount;
        private long unknownCount;
        private long watchlistCount;
        private long staffRecognized;
        private long visitorRecognized;
    }
}
