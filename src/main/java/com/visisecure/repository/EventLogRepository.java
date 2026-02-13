package com.visisecure.repository;

import com.visisecure.entity.EventLog;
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
public interface EventLogRepository extends JpaRepository<EventLog, UUID> {

    Page<EventLog> findByTenantId(UUID tenantId, Pageable pageable);

    List<EventLog> findByTenantIdAndCameraId(UUID tenantId, UUID cameraId);

    List<EventLog> findByTenantIdAndPersonId(UUID tenantId, UUID personId);

    List<EventLog> findByTenantIdAndStatus(UUID tenantId, EventLog.EventStatus status);

    List<EventLog> findByTenantIdAndPersonType(UUID tenantId, EventLog.PersonType personType);

    @Query("SELECT e FROM EventLog e WHERE e.tenant.id = :tenantId AND e.eventTime BETWEEN :startTime AND :endTime")
    List<EventLog> findByTenantIdAndEventTimeBetween(@Param("tenantId") UUID tenantId,
                                                      @Param("startTime") LocalDateTime startTime,
                                                      @Param("endTime") LocalDateTime endTime);

    @Query("SELECT e FROM EventLog e WHERE e.tenant.id = :tenantId AND e.status = 'UNKNOWN'")
    List<EventLog> findUnknownPersonsByTenantId(@Param("tenantId") UUID tenantId);

    @Query("SELECT COUNT(e) FROM EventLog e WHERE e.tenant.id = :tenantId AND e.eventTime >= :since")
    long countByTenantIdAndEventTimeAfter(@Param("tenantId") UUID tenantId, @Param("since") LocalDateTime since);

    @Query("SELECT e FROM EventLog e WHERE e.tenant.id = :tenantId ORDER BY e.eventTime DESC")
    List<EventLog> findLatestByTenantId(@Param("tenantId") UUID tenantId, Pageable pageable);
}
