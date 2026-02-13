package com.visisecure.controller;

import com.visisecure.dto.AlertDTO;
import com.visisecure.dto.ApiResponse;
import com.visisecure.service.AlertService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/alerts")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ESTATE_ADMIN', 'STAFF')")
public class AlertController {

    private final AlertService alertService;

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ESTATE_ADMIN')")
    public ResponseEntity<ApiResponse<AlertDTO.Response>> createAlert(
            @Valid @RequestBody AlertDTO.CreateRequest request) {
        return ResponseEntity.ok(alertService.createAlert(request));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Page<AlertDTO.Response>>> getAllAlerts(Pageable pageable) {
        return ResponseEntity.ok(alertService.getAllAlerts(pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<AlertDTO.Response>> getAlertById(@PathVariable UUID id) {
        return ResponseEntity.ok(alertService.getAlertById(id));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<ApiResponse<List<AlertDTO.Response>>> getAlertsByStatus(
            @PathVariable String status) {
        return ResponseEntity.ok(alertService.getAlertsByStatus(status));
    }

    @GetMapping("/severity/{severity}")
    public ResponseEntity<ApiResponse<List<AlertDTO.Response>>> getAlertsBySeverity(
            @PathVariable String severity) {
        return ResponseEntity.ok(alertService.getAlertsBySeverity(severity));
    }

    @GetMapping("/open")
    public ResponseEntity<ApiResponse<List<AlertDTO.Response>>> getOpenAlerts() {
        return ResponseEntity.ok(alertService.getOpenAlerts());
    }

    @PostMapping("/{id}/acknowledge")
    public ResponseEntity<ApiResponse<AlertDTO.Response>> acknowledgeAlert(
            @PathVariable UUID id,
            @Valid @RequestBody AlertDTO.AcknowledgeRequest request) {
        return ResponseEntity.ok(alertService.acknowledgeAlert(id, request));
    }

    @PostMapping("/{id}/resolve")
    public ResponseEntity<ApiResponse<AlertDTO.Response>> resolveAlert(
            @PathVariable UUID id,
            @Valid @RequestBody AlertDTO.ResolveRequest request) {
        return ResponseEntity.ok(alertService.resolveAlert(id, request));
    }

    @GetMapping("/statistics")
    public ResponseEntity<ApiResponse<AlertDTO.StatisticsResponse>> getAlertStatistics() {
        return ResponseEntity.ok(alertService.getAlertStatistics());
    }
}
