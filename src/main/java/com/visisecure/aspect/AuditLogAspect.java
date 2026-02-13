package com.visisecure.aspect;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.visisecure.service.AuditLogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Aspect
@Component
@RequiredArgsConstructor
@Slf4j
public class AuditLogAspect {

    private final AuditLogService auditLogService;
    private final ObjectMapper objectMapper;

    @Pointcut("@annotation(org.springframework.web.bind.annotation.PostMapping) || " +
              "@annotation(org.springframework.web.bind.annotation.PutMapping) || " +
              "@annotation(org.springframework.web.bind.annotation.PatchMapping) || " +
              "@annotation(org.springframework.web.bind.annotation.DeleteMapping)")
    public void mutatingOperations() {}

    @Pointcut("execution(* com.visisecure.controller..*(..))")
    public void controllerMethods() {}

    @Around("mutatingOperations() && controllerMethods()")
    public Object logAround(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        String className = signature.getDeclaringType().getSimpleName();
        String methodName = signature.getName();
        String action = getActionFromMethod(methodName);
        String entityType = getEntityTypeFromClass(className);
        
        Map<String, Object> oldValues = null;
        Map<String, Object> newValues = null;
        UUID entityId = null;
        
        // Extract parameters
        Object[] args = joinPoint.getArgs();
        for (Object arg : args) {
            if (arg instanceof UUID) {
                entityId = (UUID) arg;
            } else if (arg != null && !(arg instanceof String) && !(arg instanceof Number)) {
                // This is likely a DTO, convert to map
                try {
                    newValues = objectMapper.convertValue(arg, Map.class);
                } catch (Exception e) {
                    log.warn("Could not convert argument to map: {}", e.getMessage());
                }
            }
        }

        try {
            Object result = joinPoint.proceed();
            long executionTime = System.currentTimeMillis() - startTime;
            
            // Extract entity ID from result if available
            if (entityId == null && result != null) {
                try {
                    Map<String, Object> resultMap = objectMapper.convertValue(result, Map.class);
                    if (resultMap.containsKey("id")) {
                        Object id = resultMap.get("id");
                        if (id instanceof String) {
                            entityId = UUID.fromString((String) id);
                        }
                    }
                } catch (Exception e) {
                    // Ignore
                }
            }
            
            auditLogService.logSuccess(action, entityType, entityId, oldValues, newValues, executionTime);
            return result;
            
        } catch (Exception e) {
            long executionTime = System.currentTimeMillis() - startTime;
            auditLogService.logFailure(action, entityType, entityId, oldValues, newValues, 
                    e.getMessage(), executionTime);
            throw e;
        }
    }

    private String getActionFromMethod(String methodName) {
        if (methodName.startsWith("create") || methodName.startsWith("save") || methodName.startsWith("add")) {
            return "CREATE";
        } else if (methodName.startsWith("update") || methodName.startsWith("edit") || methodName.startsWith("modify")) {
            return "UPDATE";
        } else if (methodName.startsWith("delete") || methodName.startsWith("remove")) {
            return "DELETE";
        } else if (methodName.startsWith("login")) {
            return "LOGIN";
        } else if (methodName.startsWith("logout")) {
            return "LOGOUT";
        } else if (methodName.startsWith("register")) {
            return "REGISTER";
        }
        return methodName.toUpperCase();
    }

    private String getEntityTypeFromClass(String className) {
        if (className.contains("Auth")) {
            return "AUTH";
        } else if (className.contains("User")) {
            return "USER";
        } else if (className.contains("Tenant")) {
            return "TENANT";
        } else if (className.contains("Staff")) {
            return "STAFF";
        } else if (className.contains("Visitor")) {
            return "VISITOR";
        } else if (className.contains("Camera")) {
            return "CAMERA";
        } else if (className.contains("Event")) {
            return "EVENT";
        } else if (className.contains("Alert")) {
            return "ALERT";
        }
        return "UNKNOWN";
    }
}
