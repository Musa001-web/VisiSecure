package com.visisecure.controller;

import com.visisecure.dto.ApiResponse;
import com.visisecure.dto.StaffDTO;
import com.visisecure.service.StaffService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/staff")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ESTATE_ADMIN')")
public class StaffController {

    private final StaffService staffService;

    @PostMapping
    public ResponseEntity<ApiResponse<StaffDTO.Response>> createStaff(
            @Valid @RequestBody StaffDTO.CreateRequest request) {
        return ResponseEntity.ok(staffService.createStaff(request));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<StaffDTO.Response>>> getAllStaff() {
        return ResponseEntity.ok(staffService.getAllStaff());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<StaffDTO.Response>> getStaffById(@PathVariable UUID id) {
        return ResponseEntity.ok(staffService.getStaffById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<StaffDTO.Response>> updateStaff(
            @PathVariable UUID id,
            @Valid @RequestBody StaffDTO.UpdateRequest request) {
        return ResponseEntity.ok(staffService.updateStaff(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteStaff(@PathVariable UUID id) {
        return ResponseEntity.ok(staffService.deleteStaff(id));
    }

    @GetMapping("/enrollment-status/{status}")
    public ResponseEntity<ApiResponse<List<StaffDTO.Response>>> getStaffByEnrollmentStatus(
            @PathVariable String status) {
        return ResponseEntity.ok(staffService.getStaffByEnrollmentStatus(status));
    }
}
