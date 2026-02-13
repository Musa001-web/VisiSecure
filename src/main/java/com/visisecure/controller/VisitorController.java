package com.visisecure.controller;

import com.visisecure.dto.ApiResponse;
import com.visisecure.dto.VisitorDTO;
import com.visisecure.service.VisitorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/visitors")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ESTATE_ADMIN', 'STAFF')")
public class VisitorController {

    private final VisitorService visitorService;

    @PostMapping
    public ResponseEntity<ApiResponse<VisitorDTO.Response>> createVisitor(
            @Valid @RequestBody VisitorDTO.CreateRequest request) {
        return ResponseEntity.ok(visitorService.createVisitor(request));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<VisitorDTO.Response>>> getAllVisitors() {
        return ResponseEntity.ok(visitorService.getAllVisitors());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<VisitorDTO.Response>> getVisitorById(@PathVariable UUID id) {
        return ResponseEntity.ok(visitorService.getVisitorById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<VisitorDTO.Response>> updateVisitor(
            @PathVariable UUID id,
            @Valid @RequestBody VisitorDTO.UpdateRequest request) {
        return ResponseEntity.ok(visitorService.updateVisitor(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteVisitor(@PathVariable UUID id) {
        return ResponseEntity.ok(visitorService.deleteVisitor(id));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<ApiResponse<List<VisitorDTO.Response>>> getVisitorsByStatus(
            @PathVariable String status) {
        return ResponseEntity.ok(visitorService.getVisitorsByStatus(status));
    }

    @GetMapping("/date/{date}")
    public ResponseEntity<ApiResponse<List<VisitorDTO.Response>>> getVisitorsByDate(
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(visitorService.getVisitorsByDate(date));
    }

    @PostMapping("/{id}/check-in")
    public ResponseEntity<ApiResponse<VisitorDTO.Response>> checkInVisitor(@PathVariable UUID id) {
        return ResponseEntity.ok(visitorService.checkInVisitor(id));
    }

    @PostMapping("/{id}/check-out")
    public ResponseEntity<ApiResponse<VisitorDTO.Response>> checkOutVisitor(@PathVariable UUID id) {
        return ResponseEntity.ok(visitorService.checkOutVisitor(id));
    }

    @PostMapping("/{id}/enrollment-link")
    public ResponseEntity<ApiResponse<VisitorDTO.EnrollmentResponse>> generateEnrollmentLink(
            @PathVariable UUID id) {
        return ResponseEntity.ok(visitorService.generateEnrollmentLink(id));
    }
}
