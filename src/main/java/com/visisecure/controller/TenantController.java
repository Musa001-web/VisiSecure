package com.visisecure.controller;

import com.visisecure.dto.ApiResponse;
import com.visisecure.dto.TenantDTO;
import com.visisecure.entity.Tenant;
import com.visisecure.service.TenantService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/tenants")
@RequiredArgsConstructor
@PreAuthorize("hasRole('SUPER_ADMIN')")
public class TenantController {

    private final TenantService tenantService;

    @PostMapping
    public ResponseEntity<ApiResponse<Tenant>> createTenant(@Valid @RequestBody TenantDTO.CreateRequest request) {
        return ResponseEntity.ok(tenantService.createTenant(request));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<Tenant>>> getAllTenants() {
        return ResponseEntity.ok(tenantService.getAllTenants());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Tenant>> getTenantById(@PathVariable UUID id) {
        return ResponseEntity.ok(tenantService.getTenantById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Tenant>> updateTenant(
            @PathVariable UUID id,
            @Valid @RequestBody TenantDTO.UpdateRequest request) {
        return ResponseEntity.ok(tenantService.updateTenant(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteTenant(@PathVariable UUID id) {
        return ResponseEntity.ok(tenantService.deleteTenant(id));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse<Tenant>> updateTenantStatus(
            @PathVariable UUID id,
            @RequestParam Tenant.TenantStatus status) {
        return ResponseEntity.ok(tenantService.updateTenantStatus(id, status));
    }
}
