package com.visisecure.repository;

import com.visisecure.entity.Staff;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface StaffRepository extends JpaRepository<Staff, UUID> {

    Optional<Staff> findByUserId(UUID userId);

    Optional<Staff> findByEmployeeId(String employeeId);

    List<Staff> findByTenantId(UUID tenantId);

    @Query("SELECT s FROM Staff s JOIN s.user u WHERE u.tenant.id = :tenantId")
    List<Staff> findAllByTenantId(@Param("tenantId") UUID tenantId);

    List<Staff> findByFaceEnrollmentStatus(Staff.FaceEnrollmentStatus status);

    List<Staff> findByTenantIdAndFaceEnrollmentStatus(UUID tenantId, Staff.FaceEnrollmentStatus status);

    boolean existsByEmployeeId(String employeeId);

    boolean existsByUserId(UUID userId);

    @Query("SELECT COUNT(s) FROM Staff s JOIN s.user u WHERE u.tenant.id = :tenantId")
    long countByTenantId(@Param("tenantId") UUID tenantId);
}
