package com.visisecure.repository;

import com.visisecure.entity.Camera;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CameraRepository extends JpaRepository<Camera, UUID> {

    List<Camera> findByTenantId(UUID tenantId);

    List<Camera> findByTenantIdAndStatus(UUID tenantId, Camera.CameraStatus status);

    List<Camera> findByStatus(Camera.CameraStatus status);

    Optional<Camera> findByTenantIdAndName(UUID tenantId, String name);

    boolean existsByTenantIdAndName(UUID tenantId, String name);

    @Query("SELECT c FROM Camera c WHERE c.tenant.id = :tenantId AND c.status = 'ACTIVE'")
    List<Camera> findActiveCamerasByTenantId(@Param("tenantId") UUID tenantId);

    long countByTenantId(UUID tenantId);

    long countByTenantIdAndStatus(UUID tenantId, Camera.CameraStatus status);
}
