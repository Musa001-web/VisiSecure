package com.visisecure.repository;

import com.visisecure.entity.Watchlist;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface WatchlistRepository extends JpaRepository<Watchlist, UUID> {

    List<Watchlist> findByTenantId(UUID tenantId);

    List<Watchlist> findByTenantIdAndIsActive(UUID tenantId, Boolean isActive);

    List<Watchlist> findByTenantIdAndRiskLevel(UUID tenantId, Watchlist.RiskLevel riskLevel);

    List<Watchlist> findByTenantIdAndIsActiveAndRiskLevel(UUID tenantId, Boolean isActive, Watchlist.RiskLevel riskLevel);

    @Query("SELECT w FROM Watchlist w WHERE w.tenant.id = :tenantId AND w.isActive = true AND w.faceEmbeddingId IS NOT NULL")
    List<Watchlist> findActiveWithFaceEmbeddingByTenantId(@Param("tenantId") UUID tenantId);

    Optional<Watchlist> findByFaceEmbeddingId(String faceEmbeddingId);

    boolean existsByTenantIdAndFullName(UUID tenantId, String fullName);

    long countByTenantIdAndIsActive(UUID tenantId, Boolean isActive);

    long countByTenantIdAndRiskLevel(UUID tenantId, Watchlist.RiskLevel riskLevel);

    long countByTenantId(UUID tenantId);
}
