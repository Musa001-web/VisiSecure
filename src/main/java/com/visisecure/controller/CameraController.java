package com.visisecure.controller;

import com.visisecure.dto.ApiResponse;
import com.visisecure.dto.CameraDTO;
import com.visisecure.service.CameraService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/cameras")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ESTATE_ADMIN')")
public class CameraController {

    private final CameraService cameraService;

    @PostMapping
    public ResponseEntity<ApiResponse<CameraDTO.Response>> createCamera(
            @Valid @RequestBody CameraDTO.CreateRequest request) {
        return ResponseEntity.ok(cameraService.createCamera(request));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<CameraDTO.Response>>> getAllCameras() {
        return ResponseEntity.ok(cameraService.getAllCameras());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CameraDTO.Response>> getCameraById(@PathVariable UUID id) {
        return ResponseEntity.ok(cameraService.getCameraById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<CameraDTO.Response>> updateCamera(
            @PathVariable UUID id,
            @Valid @RequestBody CameraDTO.UpdateRequest request) {
        return ResponseEntity.ok(cameraService.updateCamera(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteCamera(@PathVariable UUID id) {
        return ResponseEntity.ok(cameraService.deleteCamera(id));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<ApiResponse<List<CameraDTO.Response>>> getCamerasByStatus(
            @PathVariable String status) {
        return ResponseEntity.ok(cameraService.getCamerasByStatus(status));
    }

    @PostMapping("/{id}/health-check")
    public ResponseEntity<ApiResponse<CameraDTO.Response>> updateHealthStatus(
            @PathVariable UUID id,
            @RequestParam String status) {
        return ResponseEntity.ok(cameraService.updateHealthStatus(id, status));
    }
}
