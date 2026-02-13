package com.visisecure.repository;

import com.visisecure.entity.Visitor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface VisitorRepository extends JpaRepository<Visitor, UUID> {

    List<Visitor> findByTenantId(UUID tenantId);

    List<Visitor> findByHostId(UUID hostId);

    List<Visitor> findByTenantIdAndHostId(UUID tenantId, UUID hostId);

    List<Visitor> findByVisitDate(LocalDate visitDate);

    List<Visitor> findByTenantIdAndVisitDate(UUID tenantId, LocalDate visitDate);

    List<Visitor> findByStatus(Visitor.VisitorStatus status);

    List<Visitor> findByTenantIdAndStatus(UUID tenantId, Visitor.VisitorStatus status);

    @Query("SELECT v FROM Visitor v WHERE v.tenant.id = :tenantId AND v.visitDate >= :startDate AND v.visitDate <= :endDate")
    List<Visitor> findByTenantIdAndVisitDateBetween(@Param("tenantId") UUID tenantId, 
                                                     @Param("startDate") LocalDate startDate, 
                                                     @Param("endDate") LocalDate endDate);

    @Query("SELECT v FROM Visitor v WHERE v.tenant.id = :tenantId AND v.validUntil < :now AND v.status != 'EXPIRED'")
    List<Visitor> findExpiredVisitors(@Param("tenantId") UUID tenantId, @Param("now") LocalDateTime now);

    List<Visitor> findByFaceEnrollmentStatus(Visitor.FaceEnrollmentStatus status);

    Optional<Visitor> findByEnrollmentLink(String enrollmentLink);

    long countByTenantIdAndStatus(UUID tenantId, Visitor.VisitorStatus status);
}
