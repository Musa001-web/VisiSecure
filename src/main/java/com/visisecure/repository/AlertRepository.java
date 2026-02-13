package com.visisecure.repository;

import com.visisecure.entity.Alert;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface AlertRepository extends JpaRepository<Alert, UUID> {

    Page<Alert> findByTenantId(UUID tenantId, Pageable pageable);

    List<Alert> findByTenantIdAndStatus(UUID tenantId, Alert.AlertStatus status);

    List<Alert> findByTenantIdAndSeverity(UUID tenantId, Alert.Severity severity);

    List<Alert> findByTenantIdAndAlertType(UUID tenantId, Alert.AlertType alertType);

    @Query("SELECT a FROM Alert a WHERE a.tenant.id = :tenantId AND a.status = 'OPEN'")
    List<Alert> findOpenAlertsByTenantId(@Param("tenantId") UUID tenantId);

    @Query("SELECT COUNT(a) FROM Alert a WHERE a.tenant.id = :tenantId AND a.status = 'OPEN'")
    long countOpenAlertsByTenantId(@Param("tenantId") UUID tenantId);

    @Query("SELECT a FROM Alert a WHERE a.tenant.id = :tenantId AND a.createdAt BETWEEN :start AND :end")
    List<Alert> findByTenantIdAndCreatedAtBetween(@Param("tenantId") UUID tenantId, 
                                                   @Param("start") LocalDateTime start, 
                                                   @Param("end") LocalDateTime end);

    @Query("SELECT a FROM Alert a WHERE a.tenant.id = :tenantId ORDER BY a.severity DESC, a.createdAt DESC")
    List<Alert> findAllByTenantIdOrderBySeverityAndDate(@Param("tenantId") UUID tenantId);

    @Query("SELECT a FROM Alert a WHERE a.eventLog.id = :eventLogId")
    List<Alert> findByEventLogId(@Param("eventLogId") UUID eventLogId);

    long countByTenantIdAndStatus(UUID tenantId, Alert.AlertStatus status);

    long countByTenantId(UUID tenantId);
}
