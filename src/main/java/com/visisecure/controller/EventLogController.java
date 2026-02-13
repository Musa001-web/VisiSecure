package com.visisecure.controller;

import com.visisecure.dto.ApiResponse;
import com.visisecure.dto.EventLogDTO;
import com.visisecure.service.EventLogService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/events")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ESTATE_ADMIN', 'STAFF')")
public class EventLogController {

    private final EventLogService eventLogService;

    @PostMapping
    public ResponseEntity<ApiResponse<EventLogDTO.Response>> createEventLog(
            @Valid @RequestBody EventLogDTO.CreateRequest request) {
        return ResponseEntity.ok(eventLogService.createEventLog(request));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Page<EventLogDTO.Response>>> getAllEventLogs(Pageable pageable) {
        return ResponseEntity.ok(eventLogService.getAllEventLogs(pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<EventLogDTO.Response>> getEventLogById(@PathVariable UUID id) {
        return ResponseEntity.ok(eventLogService.getEventLogById(id));
    }

    @GetMapping("/camera/{cameraId}")
    public ResponseEntity<ApiResponse<List<EventLogDTO.Response>>> getEventLogsByCamera(
            @PathVariable UUID cameraId) {
        return ResponseEntity.ok(eventLogService.getEventLogsByCamera(cameraId));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<ApiResponse<List<EventLogDTO.Response>>> getEventLogsByStatus(
            @PathVariable String status) {
        return ResponseEntity.ok(eventLogService.getEventLogsByStatus(status));
    }

    @GetMapping("/date-range")
    public ResponseEntity<ApiResponse<List<EventLogDTO.Response>>> getEventLogsByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end) {
        return ResponseEntity.ok(eventLogService.getEventLogsByDateRange(start, end));
    }

    @GetMapping("/unknown-persons")
    public ResponseEntity<ApiResponse<List<EventLogDTO.Response>>> getUnknownPersons() {
        return ResponseEntity.ok(eventLogService.getUnknownPersons());
    }

    @GetMapping("/statistics")
    public ResponseEntity<ApiResponse<EventLogDTO.StatisticsResponse>> getEventStatistics() {
        return ResponseEntity.ok(eventLogService.getEventStatistics());
    }
}
