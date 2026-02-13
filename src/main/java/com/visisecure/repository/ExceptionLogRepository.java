package com.visisecure.repository;

import com.visisecure.entity.ExceptionLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface ExceptionLogRepository extends JpaRepository<ExceptionLog, UUID> {

    List<ExceptionLog> findByTenantId(UUID tenantId);

    List<ExceptionLog> findByUserId(UUID userId);

    List<ExceptionLog> findByExceptionType(String exceptionType);

    List<ExceptionLog> findByHandled(Boolean handled);

    List<ExceptionLog> findByCreatedAtBetween(LocalDateTime start, LocalDateTime end);

    List<ExceptionLog> findByTenantIdAndCreatedAtBetween(UUID tenantId, LocalDateTime start, LocalDateTime end);

    long countByHandled(Boolean handled);
}
