package com.visisecure.service;

import com.visisecure.entity.ExceptionLog;
import com.visisecure.repository.ExceptionLogRepository;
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

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class ExceptionLogService {

    private final ExceptionLogRepository exceptionLogRepository;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void logException(Throwable exception, String requestMethod, String requestUrl,
                            String requestHeaders, String requestBody, Integer responseStatus) {
        try {
            ExceptionLog exceptionLog = ExceptionLog.builder()
                    .tenantId(TenantContext.getCurrentTenant())
                    .userId(getCurrentUserId())
                    .exceptionType(exception.getClass().getName())
                    .exceptionMessage(exception.getMessage())
                    .stackTrace(getStackTraceAsString(exception))
                    .requestMethod(requestMethod)
                    .requestUrl(requestUrl)
                    .requestHeaders(requestHeaders)
                    .requestBody(requestBody)
                    .responseStatus(responseStatus)
                    .ipAddress(getClientIpAddress())
                    .userAgent(getUserAgent())
                    .handled(false)
                    .build();

            exceptionLogRepository.save(exceptionLog);
            log.error("Exception logged: {} - {}", exception.getClass().getName(), exception.getMessage());
        } catch (Exception e) {
            log.error("Failed to log exception: {}", e.getMessage(), e);
        }
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void logException(Throwable exception) {
        logException(exception, null, null, null, null, null);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void logExceptionWithRequest(Throwable exception, HttpServletRequest request, Integer responseStatus) {
        try {
            String requestBody = null;
            String requestHeaders = null;
            
            if (request != null) {
                requestHeaders = getRequestHeaders(request);
                // Note: Request body can only be read once, so it might not be available here
                // You might need to use a RequestWrapper for this
            }

            logException(exception, 
                    request != null ? request.getMethod() : null,
                    request != null ? request.getRequestURL().toString() : null,
                    requestHeaders,
                    requestBody,
                    responseStatus);
        } catch (Exception e) {
            log.error("Failed to log exception with request: {}", e.getMessage(), e);
        }
    }

    private String getStackTraceAsString(Throwable throwable) {
        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);
        throwable.printStackTrace(pw);
        return sw.toString();
    }

    private String getRequestHeaders(HttpServletRequest request) {
        StringBuilder headers = new StringBuilder();
        java.util.Enumeration<String> headerNames = request.getHeaderNames();
        while (headerNames.hasMoreElements()) {
            String headerName = headerNames.nextElement();
            // Skip sensitive headers
            if (!headerName.equalsIgnoreCase("Authorization") && 
                !headerName.equalsIgnoreCase("Cookie")) {
                headers.append(headerName).append(": ").append(request.getHeader(headerName)).append("\n");
            }
        }
        return headers.toString();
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
