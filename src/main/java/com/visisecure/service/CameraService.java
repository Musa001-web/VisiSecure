package com.visisecure.service;

import com.visisecure.dto.ApiResponse;
import com.visisecure.dto.CameraDTO;
import com.visisecure.entity.Camera;
import com.visisecure.entity.Tenant;
import com.visisecure.entity.User;
import com.visisecure.exception.ResourceNotFoundException;
import com.visisecure.repository.CameraRepository;
import com.visisecure.repository.TenantRepository;
import com.visisecure.repository.UserRepository;
import com.visisecure.security.jwt.UserPrincipal;
import com.visisecure.util.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CameraService {

    private final CameraRepository cameraRepository;
    private final TenantRepository tenantRepository;
    private final UserRepository userRepository;

    @Transactional
    public ApiResponse<CameraDTO.Response> createCamera(CameraDTO.CreateRequest request) {
        UUID tenantId = TenantContext.getCurrentTenant();
        
        if (tenantId == null) {
            return ApiResponse.badRequest("Tenant context is required");
        }

        try {
            if (cameraRepository.existsByTenantIdAndName(tenantId, request.getName())) {
                return ApiResponse.badRequest("Camera with this name already exists");
            }

            Tenant tenant = tenantRepository.findById(tenantId)
                    .orElseThrow(() -> new ResourceNotFoundException("Tenant", "id", tenantId));

            UUID currentUserId = getCurrentUserId();
            User createdBy = currentUserId != null ? 
                    userRepository.findById(currentUserId).orElse(null) : null;

            Camera camera = Camera.builder()
                    .name(request.getName())
                    .tenant(tenant)
                    .rtspUrl(request.getRtspUrl())
                    .location(request.getLocation())
                    .coordinates(request.getCoordinates())
                    .status(Camera.CameraStatus.ACTIVE)
                    .createdBy(createdBy)
                    .build();

            Camera savedCamera = cameraRepository.save(camera);
            return ApiResponse.created(mapToResponse(savedCamera));
        } catch (ResourceNotFoundException e) {
            return ApiResponse.notFound(e.getMessage());
        } catch (Exception e) {
            return ApiResponse.internalError("Failed to create camera: " + e.getMessage());
        }
    }

    @Transactional(readOnly = true)
    public ApiResponse<List<CameraDTO.Response>> getAllCameras() {
        UUID tenantId = TenantContext.getCurrentTenant();
        
        if (tenantId == null) {
            return ApiResponse.badRequest("Tenant context is required");
        }

        try {
            List<Camera> cameras = cameraRepository.findByTenantId(tenantId);
            List<CameraDTO.Response> responses = cameras.stream()
                    .map(this::mapToResponse)
                    .collect(Collectors.toList());
            return ApiResponse.success(responses);
        } catch (Exception e) {
            return ApiResponse.internalError("Failed to retrieve cameras: " + e.getMessage());
        }
    }

    @Transactional(readOnly = true)
    public ApiResponse<CameraDTO.Response> getCameraById(UUID cameraId) {
        UUID tenantId = TenantContext.getCurrentTenant();
        
        try {
            Camera camera = cameraRepository.findById(cameraId)
                    .orElseThrow(() -> new ResourceNotFoundException("Camera", "id", cameraId));
            
            if (tenantId != null && !camera.getTenant().getId().equals(tenantId)) {
                return ApiResponse.forbidden("Access denied");
            }
            
            return ApiResponse.success(mapToResponse(camera));
        } catch (ResourceNotFoundException e) {
            return ApiResponse.notFound(e.getMessage());
        } catch (Exception e) {
            return ApiResponse.internalError("Failed to retrieve camera: " + e.getMessage());
        }
    }

    @Transactional
    public ApiResponse<CameraDTO.Response> updateCamera(UUID cameraId, CameraDTO.UpdateRequest request) {
        UUID tenantId = TenantContext.getCurrentTenant();
        
        try {
            Camera camera = cameraRepository.findById(cameraId)
                    .orElseThrow(() -> new ResourceNotFoundException("Camera", "id", cameraId));
            
            if (tenantId != null && !camera.getTenant().getId().equals(tenantId)) {
                return ApiResponse.forbidden("Access denied");
            }

            if (request.getName() != null) {
                camera.setName(request.getName());
            }
            if (request.getRtspUrl() != null) {
                camera.setRtspUrl(request.getRtspUrl());
            }
            if (request.getLocation() != null) {
                camera.setLocation(request.getLocation());
            }
            if (request.getCoordinates() != null) {
                camera.setCoordinates(request.getCoordinates());
            }
            if (request.getStatus() != null) {
                camera.setStatus(Camera.CameraStatus.valueOf(request.getStatus()));
            }

            Camera updatedCamera = cameraRepository.save(camera);
            return ApiResponse.success("Camera updated successfully", mapToResponse(updatedCamera));
        } catch (ResourceNotFoundException e) {
            return ApiResponse.notFound(e.getMessage());
        } catch (IllegalArgumentException e) {
            return ApiResponse.badRequest("Invalid status value");
        } catch (Exception e) {
            return ApiResponse.internalError("Failed to update camera: " + e.getMessage());
        }
    }

    @Transactional
    public ApiResponse<Void> deleteCamera(UUID cameraId) {
        UUID tenantId = TenantContext.getCurrentTenant();
        
        try {
            Camera camera = cameraRepository.findById(cameraId)
                    .orElseThrow(() -> new ResourceNotFoundException("Camera", "id", cameraId));
            
            if (tenantId != null && !camera.getTenant().getId().equals(tenantId)) {
                return ApiResponse.forbidden("Access denied");
            }

            camera.setStatus(Camera.CameraStatus.INACTIVE);
            cameraRepository.save(camera);
            
            return ApiResponse.success("Camera deleted successfully", null);
        } catch (ResourceNotFoundException e) {
            return ApiResponse.notFound(e.getMessage());
        } catch (Exception e) {
            return ApiResponse.internalError("Failed to delete camera: " + e.getMessage());
        }
    }

    @Transactional(readOnly = true)
    public ApiResponse<List<CameraDTO.Response>> getCamerasByStatus(String status) {
        UUID tenantId = TenantContext.getCurrentTenant();
        
        if (tenantId == null) {
            return ApiResponse.badRequest("Tenant context is required");
        }

        try {
            Camera.CameraStatus cameraStatus = Camera.CameraStatus.valueOf(status);
            List<Camera> cameras = cameraRepository.findByTenantIdAndStatus(tenantId, cameraStatus);
            List<CameraDTO.Response> responses = cameras.stream()
                    .map(this::mapToResponse)
                    .collect(Collectors.toList());
            return ApiResponse.success(responses);
        } catch (IllegalArgumentException e) {
            return ApiResponse.badRequest("Invalid status value");
        } catch (Exception e) {
            return ApiResponse.internalError("Failed to retrieve cameras: " + e.getMessage());
        }
    }

    @Transactional
    public ApiResponse<CameraDTO.Response> updateHealthStatus(UUID cameraId, String status) {
        UUID tenantId = TenantContext.getCurrentTenant();
        
        try {
            Camera camera = cameraRepository.findById(cameraId)
                    .orElseThrow(() -> new ResourceNotFoundException("Camera", "id", cameraId));
            
            if (tenantId != null && !camera.getTenant().getId().equals(tenantId)) {
                return ApiResponse.forbidden("Access denied");
            }

            Camera.CameraStatus cameraStatus = Camera.CameraStatus.valueOf(status);
            camera.setStatus(cameraStatus);
            camera.setLastSeenAt(LocalDateTime.now());
            
            Camera updatedCamera = cameraRepository.save(camera);
            return ApiResponse.success("Camera health status updated", mapToResponse(updatedCamera));
        } catch (ResourceNotFoundException e) {
            return ApiResponse.notFound(e.getMessage());
        } catch (IllegalArgumentException e) {
            return ApiResponse.badRequest("Invalid status value");
        } catch (Exception e) {
            return ApiResponse.internalError("Failed to update camera status: " + e.getMessage());
        }
    }

    private UUID getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof UserPrincipal) {
            return ((UserPrincipal) authentication.getPrincipal()).getId();
        }
        return null;
    }

    private CameraDTO.Response mapToResponse(Camera camera) {
        return CameraDTO.Response.builder()
                .cameraId(camera.getId())
                .name(camera.getName())
                .tenantId(camera.getTenant().getId())
                .tenantName(camera.getTenant().getName())
                .rtspUrl(camera.getRtspUrl())
                .location(camera.getLocation())
                .coordinates(camera.getCoordinates())
                .status(camera.getStatus().name())
                .lastSeenAt(camera.getLastSeenAt())
                .createdAt(camera.getCreatedAt())
                .build();
    }
}
