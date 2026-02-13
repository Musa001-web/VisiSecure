package com.visisecure.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.visisecure.entity.AuditLog;
import com.visisecure.repository.AuditLogRepository;
import com.visisecure.security.jwt.UserPrincipal;
import com.visisecure.util.TenantContext;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;
    private final ObjectMapper objectMapper;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void logActivity(String action, String entityType, UUID entityId, 
                           Map<String, Object> oldValues, Map<String, Object> newValues, 
                           Boolean success, String errorMessage, Long executionTimeMs) {
        try {
            AuditLog auditLog = AuditLog.builder()
                    .tenantId(TenantContext.getCurrentTenant())
                    .userId(getCurrentUserId())
                    .action(action)
                    .entityType(entityType)
                    .entityId(entityId)
                    .oldValues(oldValues)
                    .newValues(newValues)
                    .success(success)
                    .errorMessage(errorMessage)
                    .executionTimeMs(executionTimeMs)
                    .ipAddress(getClientIpAddress())
                    .userAgent(getUserAgent())
                    .build();

            auditLogRepository.save(auditLog);
            log.debug("Audit log created: {} - {} - Success: {}", action, entityType, success);
        } catch (Exception e) {
            log.error("Failed to create audit log: {}", e.getMessage(), e);
        }
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void logSuccess(String action, String entityType, UUID entityId,
                          Map<String, Object> oldValues, Map<String, Object> newValues,
                          Long executionTimeMs) {
        logActivity(action, entityType, entityId, oldValues, newValues, true, null, executionTimeMs);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void logFailure(String action, String entityType, UUID entityId,
                          Map<String, Object> oldValues, Map<String, Object> newValues,
                          String errorMessage, Long executionTimeMs) {
        logActivity(action, entityType, entityId, oldValues, newValues, false, errorMessage, executionTimeMs);
    }

    private UUID getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof UserPrincipal) {
            UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
            return userPrincipal.getId();
        }
        return null;
    }

    private String getClientIpAddress() {
        try {
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                HttpServletRequest request = attributes.getRequest();
                String xForwardedFor = request.getHeader("X-Forwarded-For");
                if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
                    return xForwardedFor.split(",")[0].trim();
                }
                return request.getRemoteAddr();
            }
        } catch (Exception e) {
            log.warn("Could not get client IP address: {}", e.getMessage());
        }
        return null;
    }

    private String getUserAgent() {
        try {
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                HttpServletRequest request = attributes.getRequest();
                return request.getHeader("User-Agent");
            }
        } catch (Exception e) {
            log.warn("Could not get user agent: {}", e.getMessage());
        }
        return null;
    }
}
