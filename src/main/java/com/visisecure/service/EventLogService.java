package com.visisecure.service;

import com.visisecure.dto.ApiResponse;
import com.visisecure.dto.EventLogDTO;
import com.visisecure.entity.Alert;
import com.visisecure.entity.Camera;
import com.visisecure.entity.EventLog;
import com.visisecure.entity.Staff;
import com.visisecure.entity.Visitor;
import com.visisecure.entity.Watchlist;
import com.visisecure.exception.ResourceNotFoundException;
import com.visisecure.repository.CameraRepository;
import com.visisecure.repository.EventLogRepository;
import com.visisecure.repository.StaffRepository;
import com.visisecure.repository.VisitorRepository;
import com.visisecure.repository.WatchlistRepository;
import com.visisecure.util.TenantContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class EventLogService {

    private final EventLogRepository eventLogRepository;
    private final CameraRepository cameraRepository;
    private final StaffRepository staffRepository;
    private final VisitorRepository visitorRepository;
    private final WatchlistRepository watchlistRepository;
    private final AlertService alertService;

    @Transactional
    public ApiResponse<EventLogDTO.Response> createEventLog(EventLogDTO.CreateRequest request) {
        UUID tenantId = TenantContext.getCurrentTenant();
        
        if (tenantId == null) {
            return ApiResponse.badRequest("Tenant context is required");
        }

        try {
            Camera camera = cameraRepository.findById(request.getCameraId())
                    .orElseThrow(() -> new ResourceNotFoundException("Camera", "id", request.getCameraId()));

            if (!camera.getTenant().getId().equals(tenantId)) {
                return ApiResponse.forbidden("Camera does not belong to this tenant");
            }

            EventLog eventLog = EventLog.builder()
                    .camera(camera)
                    .tenant(camera.getTenant())
                    .personId(request.getPersonId())
                    .personType(request.getPersonType() != null ? 
                            EventLog.PersonType.valueOf(request.getPersonType()) : null)
                    .snapshotPath(request.getSnapshotPath())
                    .snapshotUrl(request.getSnapshotUrl())
                    .status(request.getStatus() != null ? 
                            EventLog.EventStatus.valueOf(request.getStatus()) : EventLog.EventStatus.UNKNOWN)
                    .confidenceScore(request.getConfidenceScore())
                    .eventTime(request.getEventTime() != null ? request.getEventTime() : LocalDateTime.now())
                    .build();

            EventLog savedEventLog = eventLogRepository.save(eventLog);
            
            // Create alerts for specific event types
            createAlertIfNeeded(savedEventLog);
            
            return ApiResponse.created(mapToResponse(savedEventLog));
        } catch (ResourceNotFoundException e) {
            return ApiResponse.notFound(e.getMessage());
        } catch (IllegalArgumentException e) {
            return ApiResponse.badRequest("Invalid enum value: " + e.getMessage());
        } catch (Exception e) {
            return ApiResponse.internalError("Failed to create event log: " + e.getMessage());
        }
    }

    private void createAlertIfNeeded(EventLog eventLog) {
        try {
            if (eventLog.getStatus() == EventLog.EventStatus.UNKNOWN) {
                // Create alert for unknown person
                String message = String.format("Unknown person detected at camera '%s' on %s", 
                        eventLog.getCamera() != null ? eventLog.getCamera().getName() : "Unknown",
                        eventLog.getEventTime());
                
                ApiResponse<com.visisecure.dto.AlertDTO.Response> alertResponse = 
                        alertService.createAlertFromEvent(eventLog.getId(), Alert.AlertType.UNKNOWN_PERSON, 
                                Alert.Severity.HIGH, message);
                
                if (alertResponse.getResponseCode().equals("01")) {
                    log.info("Alert created for unknown person detection: {}", eventLog.getId());
                }
            } else if (eventLog.getStatus() == EventLog.EventStatus.WATCHLIST) {
                // Check watchlist details for severity
                Watchlist.RiskLevel riskLevel = Watchlist.RiskLevel.MEDIUM;
                String personName = "Unknown";
                
                if (eventLog.getPersonId() != null) {
                    Optional<Watchlist> watchlist = watchlistRepository.findById(eventLog.getPersonId());
                    if (watchlist.isPresent()) {
                        riskLevel = watchlist.get().getRiskLevel();
                        personName = watchlist.get().getFullName();
                    }
                }
                
                Alert.Severity severity = mapRiskLevelToSeverity(riskLevel);
                String message = String.format("Watchlist match: '%s' detected at camera '%s' on %s", 
                        personName,
                        eventLog.getCamera() != null ? eventLog.getCamera().getName() : "Unknown",
                        eventLog.getEventTime());
                
                ApiResponse<com.visisecure.dto.AlertDTO.Response> alertResponse = 
                        alertService.createAlertFromEvent(eventLog.getId(), Alert.AlertType.WATCHLIST_MATCH, 
                                severity, message);
                
                if (alertResponse.getResponseCode().equals("01")) {
                    log.info("Alert created for watchlist match: {}", eventLog.getId());
                }
            }
        } catch (Exception e) {
            log.error("Failed to create alert for event {}: {}", eventLog.getId(), e.getMessage());
            // Don't throw - alert creation failure shouldn't fail the event logging
        }
    }

    private Alert.Severity mapRiskLevelToSeverity(Watchlist.RiskLevel riskLevel) {
        return switch (riskLevel) {
            case CRITICAL -> Alert.Severity.CRITICAL;
            case HIGH -> Alert.Severity.HIGH;
            case MEDIUM -> Alert.Severity.MEDIUM;
            case LOW -> Alert.Severity.LOW;
        };
    }

    @Transactional(readOnly = true)
    public ApiResponse<Page<EventLogDTO.Response>> getAllEventLogs(Pageable pageable) {
        UUID tenantId = TenantContext.getCurrentTenant();
        
        if (tenantId == null) {
            return ApiResponse.badRequest("Tenant context is required");
        }

        try {
            Page<EventLog> eventLogs = eventLogRepository.findByTenantId(tenantId, pageable);
            Page<EventLogDTO.Response> responses = eventLogs.map(this::mapToResponse);
            return ApiResponse.success(responses);
        } catch (Exception e) {
            return ApiResponse.internalError("Failed to retrieve event logs: " + e.getMessage());
        }
    }

    @Transactional(readOnly = true)
    public ApiResponse<EventLogDTO.Response> getEventLogById(UUID eventId) {
        UUID tenantId = TenantContext.getCurrentTenant();
        
        try {
            EventLog eventLog = eventLogRepository.findById(eventId)
                    .orElseThrow(() -> new ResourceNotFoundException("EventLog", "id", eventId));
            
            if (tenantId != null && !eventLog.getTenant().getId().equals(tenantId)) {
                return ApiResponse.forbidden("Access denied");
            }
            
            return ApiResponse.success(mapToResponse(eventLog));
        } catch (ResourceNotFoundException e) {
            return ApiResponse.notFound(e.getMessage());
        } catch (Exception e) {
            return ApiResponse.internalError("Failed to retrieve event log: " + e.getMessage());
        }
    }

    @Transactional(readOnly = true)
    public ApiResponse<List<EventLogDTO.Response>> getEventLogsByCamera(UUID cameraId) {
        UUID tenantId = TenantContext.getCurrentTenant();
        
        if (tenantId == null) {
            return ApiResponse.badRequest("Tenant context is required");
        }

        try {
            List<EventLog> eventLogs = eventLogRepository.findByTenantIdAndCameraId(tenantId, cameraId);
            List<EventLogDTO.Response> responses = eventLogs.stream()
                    .map(this::mapToResponse)
                    .collect(Collectors.toList());
            return ApiResponse.success(responses);
        } catch (Exception e) {
            return ApiResponse.internalError("Failed to retrieve event logs: " + e.getMessage());
        }
    }

    @Transactional(readOnly = true)
    public ApiResponse<List<EventLogDTO.Response>> getEventLogsByStatus(String status) {
        UUID tenantId = TenantContext.getCurrentTenant();
        
        if (tenantId == null) {
            return ApiResponse.badRequest("Tenant context is required");
        }

        try {
            EventLog.EventStatus eventStatus = EventLog.EventStatus.valueOf(status);
            List<EventLog> eventLogs = eventLogRepository.findByTenantIdAndStatus(tenantId, eventStatus);
            List<EventLogDTO.Response> responses = eventLogs.stream()
                    .map(this::mapToResponse)
                    .collect(Collectors.toList());
            return ApiResponse.success(responses);
        } catch (IllegalArgumentException e) {
            return ApiResponse.badRequest("Invalid status value");
        } catch (Exception e) {
            return ApiResponse.internalError("Failed to retrieve event logs: " + e.getMessage());
        }
    }

    @Transactional(readOnly = true)
    public ApiResponse<List<EventLogDTO.Response>> getEventLogsByDateRange(LocalDateTime start, LocalDateTime end) {
        UUID tenantId = TenantContext.getCurrentTenant();
        
        if (tenantId == null) {
            return ApiResponse.badRequest("Tenant context is required");
        }

        try {
            List<EventLog> eventLogs = eventLogRepository.findByTenantIdAndEventTimeBetween(tenantId, start, end);
            List<EventLogDTO.Response> responses = eventLogs.stream()
                    .map(this::mapToResponse)
                    .collect(Collectors.toList());
            return ApiResponse.success(responses);
        } catch (Exception e) {
            return ApiResponse.internalError("Failed to retrieve event logs: " + e.getMessage());
        }
    }

    @Transactional(readOnly = true)
    public ApiResponse<List<EventLogDTO.Response>> getUnknownPersons() {
        UUID tenantId = TenantContext.getCurrentTenant();
        
        if (tenantId == null) {
            return ApiResponse.badRequest("Tenant context is required");
        }

        try {
            List<EventLog> eventLogs = eventLogRepository.findUnknownPersonsByTenantId(tenantId);
            List<EventLogDTO.Response> responses = eventLogs.stream()
                    .map(this::mapToResponse)
                    .collect(Collectors.toList());
            return ApiResponse.success(responses);
        } catch (Exception e) {
            return ApiResponse.internalError("Failed to retrieve unknown persons: " + e.getMessage());
        }
    }

    @Transactional(readOnly = true)
    public ApiResponse<EventLogDTO.StatisticsResponse> getEventStatistics() {
        UUID tenantId = TenantContext.getCurrentTenant();
        
        if (tenantId == null) {
            return ApiResponse.badRequest("Tenant context is required");
        }

        try {
            LocalDateTime since = LocalDateTime.now().minusDays(30);
            
            long totalEvents = eventLogRepository.countByTenantIdAndEventTimeAfter(tenantId, since);
            long recognizedCount = eventLogRepository.findByTenantIdAndStatus(tenantId, EventLog.EventStatus.RECOGNIZED).size();
            long unknownCount = eventLogRepository.findByTenantIdAndStatus(tenantId, EventLog.EventStatus.UNKNOWN).size();
            long watchlistCount = eventLogRepository.findByTenantIdAndStatus(tenantId, EventLog.EventStatus.WATCHLIST).size();
            
            long staffRecognized = eventLogRepository.findByTenantIdAndPersonType(tenantId, EventLog.PersonType.STAFF).size();
            long visitorRecognized = eventLogRepository.findByTenantIdAndPersonType(tenantId, EventLog.PersonType.VISITOR).size();

            EventLogDTO.StatisticsResponse statistics = EventLogDTO.StatisticsResponse.builder()
                    .totalEvents(totalEvents)
                    .recognizedCount(recognizedCount)
                    .unknownCount(unknownCount)
                    .watchlistCount(watchlistCount)
                    .staffRecognized(staffRecognized)
                    .visitorRecognized(visitorRecognized)
                    .build();

            return ApiResponse.success(statistics);
        } catch (Exception e) {
            return ApiResponse.internalError("Failed to retrieve statistics: " + e.getMessage());
        }
    }

    private EventLogDTO.Response mapToResponse(EventLog eventLog) {
        String personName = null;
        
        // Try to get person name if personId is available
        if (eventLog.getPersonId() != null && eventLog.getPersonType() != null) {
            try {
                if (eventLog.getPersonType() == EventLog.PersonType.STAFF) {
                    personName = staffRepository.findById(eventLog.getPersonId())
                            .map(staff -> staff.getUser().getFullName())
                            .orElse(null);
                } else if (eventLog.getPersonType() == EventLog.PersonType.VISITOR) {
                    personName = visitorRepository.findById(eventLog.getPersonId())
                            .map(Visitor::getFullName)
                            .orElse(null);
                }
            } catch (Exception e) {
                // Ignore if person not found
            }
        }

        return EventLogDTO.Response.builder()
                .eventId(eventLog.getId())
                .cameraId(eventLog.getCamera() != null ? eventLog.getCamera().getId() : null)
                .cameraName(eventLog.getCamera() != null ? eventLog.getCamera().getName() : null)
                .tenantId(eventLog.getTenant() != null ? eventLog.getTenant().getId() : null)
                .tenantName(eventLog.getTenant() != null ? eventLog.getTenant().getName() : null)
                .personId(eventLog.getPersonId())
                .personType(eventLog.getPersonType() != null ? eventLog.getPersonType().name() : null)
                .personName(personName)
                .snapshotPath(eventLog.getSnapshotPath())
                .snapshotUrl(eventLog.getSnapshotUrl())
                .status(eventLog.getStatus().name())
                .confidenceScore(eventLog.getConfidenceScore())
                .eventTime(eventLog.getEventTime())
                .createdAt(eventLog.getCreatedAt())
                .build();
    }
}
