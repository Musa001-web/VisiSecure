package com.visisecure.service;

import com.visisecure.dto.AlertDTO;
import com.visisecure.dto.ApiResponse;
import com.visisecure.entity.Alert;
import com.visisecure.entity.EventLog;
import com.visisecure.entity.Tenant;
import com.visisecure.entity.User;
import com.visisecure.exception.ResourceNotFoundException;
import com.visisecure.repository.AlertRepository;
import com.visisecure.repository.EventLogRepository;
import com.visisecure.repository.TenantRepository;
import com.visisecure.repository.UserRepository;
import com.visisecure.security.jwt.UserPrincipal;
import com.visisecure.util.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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
public class AlertService {

    private final AlertRepository alertRepository;
    private final EventLogRepository eventLogRepository;
    private final TenantRepository tenantRepository;
    private final UserRepository userRepository;

    @Transactional
    public ApiResponse<AlertDTO.Response> createAlert(AlertDTO.CreateRequest request) {
        UUID tenantId = TenantContext.getCurrentTenant();
        
        if (tenantId == null) {
            return ApiResponse.badRequest("Tenant context is required");
        }

        try {
            Tenant tenant = tenantRepository.findById(tenantId)
                    .orElseThrow(() -> new ResourceNotFoundException("Tenant", "id", tenantId));

            EventLog eventLog = eventLogRepository.findById(request.getEventLogId())
                    .orElseThrow(() -> new ResourceNotFoundException("EventLog", "id", request.getEventLogId()));

            if (!eventLog.getTenant().getId().equals(tenantId)) {
                return ApiResponse.forbidden("Event log does not belong to this tenant");
            }

            Alert alert = Alert.builder()
                    .tenant(tenant)
                    .eventLog(eventLog)
                    .alertType(Alert.AlertType.valueOf(request.getAlertType()))
                    .severity(Alert.Severity.valueOf(request.getSeverity()))
                    .message(request.getMessage())
                    .status(Alert.AlertStatus.OPEN)
                    .build();

            Alert savedAlert = alertRepository.save(alert);
            return ApiResponse.created(mapToResponse(savedAlert));
        } catch (ResourceNotFoundException e) {
            return ApiResponse.notFound(e.getMessage());
        } catch (IllegalArgumentException e) {
            return ApiResponse.badRequest("Invalid enum value: " + e.getMessage());
        } catch (Exception e) {
            return ApiResponse.internalError("Failed to create alert: " + e.getMessage());
        }
    }

    @Transactional
    public ApiResponse<AlertDTO.Response> createAlertFromEvent(UUID eventLogId, Alert.AlertType alertType, 
                                                                Alert.Severity severity, String message) {
        UUID tenantId = TenantContext.getCurrentTenant();
        
        if (tenantId == null) {
            return ApiResponse.badRequest("Tenant context is required");
        }

        try {
            EventLog eventLog = eventLogRepository.findById(eventLogId)
                    .orElseThrow(() -> new ResourceNotFoundException("EventLog", "id", eventLogId));

            Tenant tenant = tenantRepository.findById(tenantId)
                    .orElseThrow(() -> new ResourceNotFoundException("Tenant", "id", tenantId));

            Alert alert = Alert.builder()
                    .tenant(tenant)
                    .eventLog(eventLog)
                    .alertType(alertType)
                    .severity(severity)
                    .message(message)
                    .status(Alert.AlertStatus.OPEN)
                    .build();

            Alert savedAlert = alertRepository.save(alert);
            return ApiResponse.created(mapToResponse(savedAlert));
        } catch (ResourceNotFoundException e) {
            return ApiResponse.notFound(e.getMessage());
        } catch (Exception e) {
            return ApiResponse.internalError("Failed to create alert: " + e.getMessage());
        }
    }

    @Transactional(readOnly = true)
    public ApiResponse<Page<AlertDTO.Response>> getAllAlerts(Pageable pageable) {
        UUID tenantId = TenantContext.getCurrentTenant();
        
        if (tenantId == null) {
            return ApiResponse.badRequest("Tenant context is required");
        }

        try {
            Page<Alert> alerts = alertRepository.findByTenantId(tenantId, pageable);
            Page<AlertDTO.Response> responses = alerts.map(this::mapToResponse);
            return ApiResponse.success(responses);
        } catch (Exception e) {
            return ApiResponse.internalError("Failed to retrieve alerts: " + e.getMessage());
        }
    }

    @Transactional(readOnly = true)
    public ApiResponse<AlertDTO.Response> getAlertById(UUID alertId) {
        UUID tenantId = TenantContext.getCurrentTenant();
        
        try {
            Alert alert = alertRepository.findById(alertId)
                    .orElseThrow(() -> new ResourceNotFoundException("Alert", "id", alertId));
            
            if (tenantId != null && !alert.getTenant().getId().equals(tenantId)) {
                return ApiResponse.forbidden("Access denied");
            }
            
            return ApiResponse.success(mapToResponse(alert));
        } catch (ResourceNotFoundException e) {
            return ApiResponse.notFound(e.getMessage());
        } catch (Exception e) {
            return ApiResponse.internalError("Failed to retrieve alert: " + e.getMessage());
        }
    }

    @Transactional(readOnly = true)
    public ApiResponse<List<AlertDTO.Response>> getAlertsByStatus(String status) {
        UUID tenantId = TenantContext.getCurrentTenant();
        
        if (tenantId == null) {
            return ApiResponse.badRequest("Tenant context is required");
        }

        try {
            Alert.AlertStatus alertStatus = Alert.AlertStatus.valueOf(status);
            List<Alert> alerts = alertRepository.findByTenantIdAndStatus(tenantId, alertStatus);
            List<AlertDTO.Response> responses = alerts.stream()
                    .map(this::mapToResponse)
                    .collect(Collectors.toList());
            return ApiResponse.success(responses);
        } catch (IllegalArgumentException e) {
            return ApiResponse.badRequest("Invalid status value");
        } catch (Exception e) {
            return ApiResponse.internalError("Failed to retrieve alerts: " + e.getMessage());
        }
    }

    @Transactional(readOnly = true)
    public ApiResponse<List<AlertDTO.Response>> getAlertsBySeverity(String severity) {
        UUID tenantId = TenantContext.getCurrentTenant();
        
        if (tenantId == null) {
            return ApiResponse.badRequest("Tenant context is required");
        }

        try {
            Alert.Severity alertSeverity = Alert.Severity.valueOf(severity);
            List<Alert> alerts = alertRepository.findByTenantIdAndSeverity(tenantId, alertSeverity);
            List<AlertDTO.Response> responses = alerts.stream()
                    .map(this::mapToResponse)
                    .collect(Collectors.toList());
            return ApiResponse.success(responses);
        } catch (IllegalArgumentException e) {
            return ApiResponse.badRequest("Invalid severity value");
        } catch (Exception e) {
            return ApiResponse.internalError("Failed to retrieve alerts: " + e.getMessage());
        }
    }

    @Transactional(readOnly = true)
    public ApiResponse<List<AlertDTO.Response>> getOpenAlerts() {
        UUID tenantId = TenantContext.getCurrentTenant();
        
        if (tenantId == null) {
            return ApiResponse.badRequest("Tenant context is required");
        }

        try {
            List<Alert> alerts = alertRepository.findOpenAlertsByTenantId(tenantId);
            List<AlertDTO.Response> responses = alerts.stream()
                    .map(this::mapToResponse)
                    .collect(Collectors.toList());
            return ApiResponse.success(responses);
        } catch (Exception e) {
            return ApiResponse.internalError("Failed to retrieve alerts: " + e.getMessage());
        }
    }

    @Transactional
    public ApiResponse<AlertDTO.Response> acknowledgeAlert(UUID alertId, AlertDTO.AcknowledgeRequest request) {
        UUID tenantId = TenantContext.getCurrentTenant();
        UUID currentUserId = getCurrentUserId();
        
        try {
            Alert alert = alertRepository.findById(alertId)
                    .orElseThrow(() -> new ResourceNotFoundException("Alert", "id", alertId));
            
            if (tenantId != null && !alert.getTenant().getId().equals(tenantId)) {
                return ApiResponse.forbidden("Access denied");
            }

            if (alert.getStatus() != Alert.AlertStatus.OPEN) {
                return ApiResponse.badRequest("Alert is not in OPEN status");
            }

            User currentUser = currentUserId != null ? 
                    userRepository.findById(currentUserId).orElse(null) : null;

            alert.setStatus(Alert.AlertStatus.ACKNOWLEDGED);
            alert.setAcknowledgedBy(currentUser);
            alert.setAcknowledgedAt(LocalDateTime.now());

            Alert updatedAlert = alertRepository.save(alert);
            return ApiResponse.success("Alert acknowledged successfully", mapToResponse(updatedAlert));
        } catch (ResourceNotFoundException e) {
            return ApiResponse.notFound(e.getMessage());
        } catch (Exception e) {
            return ApiResponse.internalError("Failed to acknowledge alert: " + e.getMessage());
        }
    }

    @Transactional
    public ApiResponse<AlertDTO.Response> resolveAlert(UUID alertId, AlertDTO.ResolveRequest request) {
        UUID tenantId = TenantContext.getCurrentTenant();
        UUID currentUserId = getCurrentUserId();
        
        try {
            Alert alert = alertRepository.findById(alertId)
                    .orElseThrow(() -> new ResourceNotFoundException("Alert", "id", alertId));
            
            if (tenantId != null && !alert.getTenant().getId().equals(tenantId)) {
                return ApiResponse.forbidden("Access denied");
            }

            if (alert.getStatus() == Alert.AlertStatus.RESOLVED) {
                return ApiResponse.badRequest("Alert is already resolved");
            }

            User currentUser = currentUserId != null ? 
                    userRepository.findById(currentUserId).orElse(null) : null;

            alert.setStatus(Alert.AlertStatus.RESOLVED);
            alert.setResolvedBy(currentUser);
            alert.setResolvedAt(LocalDateTime.now());

            Alert updatedAlert = alertRepository.save(alert);
            return ApiResponse.success("Alert resolved successfully", mapToResponse(updatedAlert));
        } catch (ResourceNotFoundException e) {
            return ApiResponse.notFound(e.getMessage());
        } catch (Exception e) {
            return ApiResponse.internalError("Failed to resolve alert: " + e.getMessage());
        }
    }

    @Transactional(readOnly = true)
    public ApiResponse<AlertDTO.StatisticsResponse> getAlertStatistics() {
        UUID tenantId = TenantContext.getCurrentTenant();
        
        if (tenantId == null) {
            return ApiResponse.badRequest("Tenant context is required");
        }

        try {
            long totalAlerts = alertRepository.countByTenantId(tenantId);
            long openAlerts = alertRepository.countByTenantIdAndStatus(tenantId, Alert.AlertStatus.OPEN);
            long acknowledgedAlerts = alertRepository.countByTenantIdAndStatus(tenantId, Alert.AlertStatus.ACKNOWLEDGED);
            long resolvedAlerts = alertRepository.countByTenantIdAndStatus(tenantId, Alert.AlertStatus.RESOLVED);

            long criticalAlerts = alertRepository.findByTenantIdAndSeverity(tenantId, Alert.Severity.CRITICAL).size();
            long highAlerts = alertRepository.findByTenantIdAndSeverity(tenantId, Alert.Severity.HIGH).size();
            long mediumAlerts = alertRepository.findByTenantIdAndSeverity(tenantId, Alert.Severity.MEDIUM).size();
            long lowAlerts = alertRepository.findByTenantIdAndSeverity(tenantId, Alert.Severity.LOW).size();

            AlertDTO.StatisticsResponse statistics = AlertDTO.StatisticsResponse.builder()
                    .totalAlerts(totalAlerts)
                    .openAlerts(openAlerts)
                    .acknowledgedAlerts(acknowledgedAlerts)
                    .resolvedAlerts(resolvedAlerts)
                    .criticalAlerts(criticalAlerts)
                    .highAlerts(highAlerts)
                    .mediumAlerts(mediumAlerts)
                    .lowAlerts(lowAlerts)
                    .build();

            return ApiResponse.success(statistics);
        } catch (Exception e) {
            return ApiResponse.internalError("Failed to retrieve statistics: " + e.getMessage());
        }
    }

    private UUID getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof UserPrincipal) {
            return ((UserPrincipal) authentication.getPrincipal()).getId();
        }
        return null;
    }

    private AlertDTO.Response mapToResponse(Alert alert) {
        return AlertDTO.Response.builder()
                .alertId(alert.getId())
                .tenantId(alert.getTenant() != null ? alert.getTenant().getId() : null)
                .tenantName(alert.getTenant() != null ? alert.getTenant().getName() : null)
                .eventLogId(alert.getEventLog() != null ? alert.getEventLog().getId() : null)
                .alertType(alert.getAlertType().name())
                .severity(alert.getSeverity().name())
                .message(alert.getMessage())
                .status(alert.getStatus().name())
                .acknowledgedById(alert.getAcknowledgedById())
                .acknowledgedByName(alert.getAcknowledgedBy() != null ? alert.getAcknowledgedBy().getFullName() : null)
                .acknowledgedAt(alert.getAcknowledgedAt())
                .resolvedById(alert.getResolvedById())
                .resolvedByName(alert.getResolvedBy() != null ? alert.getResolvedBy().getFullName() : null)
                .resolvedAt(alert.getResolvedAt())
                .createdAt(alert.getCreatedAt())
                .build();
    }
}
