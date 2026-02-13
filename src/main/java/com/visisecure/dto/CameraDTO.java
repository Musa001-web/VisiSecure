package com.visisecure.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

public class CameraDTO {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreateRequest {
        @NotBlank(message = "Camera name is required")
        private String name;

        @NotBlank(message = "RTSP URL is required")
        private String rtspUrl;

        private String location;

        private String coordinates;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UpdateRequest {
        private String name;
        private String rtspUrl;
        private String location;
        private String coordinates;
        private String status;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {
        private UUID cameraId;
        private String name;
        private UUID tenantId;
        private String tenantName;
        private String rtspUrl;
        private String location;
        private String coordinates;
        private String status;
        private LocalDateTime lastSeenAt;
        private LocalDateTime createdAt;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class HealthCheckRequest {
        private UUID cameraId;
        private String status;
    }
}
