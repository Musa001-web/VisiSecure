package com.visisecure.service;

import com.visisecure.dto.ApiResponse;
import com.visisecure.dto.WatchlistDTO;
import com.visisecure.entity.Tenant;
import com.visisecure.entity.User;
import com.visisecure.entity.Watchlist;
import com.visisecure.exception.ResourceNotFoundException;
import com.visisecure.repository.TenantRepository;
import com.visisecure.repository.UserRepository;
import com.visisecure.repository.WatchlistRepository;
import com.visisecure.security.jwt.UserPrincipal;
import com.visisecure.util.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class WatchlistService {

    private final WatchlistRepository watchlistRepository;
    private final TenantRepository tenantRepository;
    private final UserRepository userRepository;

    @Transactional
    public ApiResponse<WatchlistDTO.Response> createWatchlistEntry(WatchlistDTO.CreateRequest request) {
        UUID tenantId = TenantContext.getCurrentTenant();
        
        if (tenantId == null) {
            return ApiResponse.badRequest("Tenant context is required");
        }

        try {
            Tenant tenant = tenantRepository.findById(tenantId)
                    .orElseThrow(() -> new ResourceNotFoundException("Tenant", "id", tenantId));

            if (watchlistRepository.existsByTenantIdAndFullName(tenantId, request.getFullName())) {
                return ApiResponse.badRequest("Person with this name already exists in watchlist");
            }

            UUID currentUserId = getCurrentUserId();
            User createdBy = currentUserId != null ? 
                    userRepository.findById(currentUserId).orElse(null) : null;

            Watchlist watchlist = Watchlist.builder()
                    .tenant(tenant)
                    .fullName(request.getFullName())
                    .reason(request.getReason())
                    .riskLevel(Watchlist.RiskLevel.valueOf(request.getRiskLevel()))
                    .faceEmbeddingId(request.getFaceEmbeddingId())
                    .isActive(true)
                    .createdBy(createdBy)
                    .build();

            Watchlist savedWatchlist = watchlistRepository.save(watchlist);
            return ApiResponse.created(mapToResponse(savedWatchlist));
        } catch (ResourceNotFoundException e) {
            return ApiResponse.notFound(e.getMessage());
        } catch (IllegalArgumentException e) {
            return ApiResponse.badRequest("Invalid risk level value");
        } catch (Exception e) {
            return ApiResponse.internalError("Failed to create watchlist entry: " + e.getMessage());
        }
    }

    @Transactional(readOnly = true)
    public ApiResponse<List<WatchlistDTO.Response>> getAllWatchlistEntries() {
        UUID tenantId = TenantContext.getCurrentTenant();
        
        if (tenantId == null) {
            return ApiResponse.badRequest("Tenant context is required");
        }

        try {
            List<Watchlist> entries = watchlistRepository.findByTenantId(tenantId);
            List<WatchlistDTO.Response> responses = entries.stream()
                    .map(this::mapToResponse)
                    .collect(Collectors.toList());
            return ApiResponse.success(responses);
        } catch (Exception e) {
            return ApiResponse.internalError("Failed to retrieve watchlist: " + e.getMessage());
        }
    }

    @Transactional(readOnly = true)
    public ApiResponse<WatchlistDTO.Response> getWatchlistEntryById(UUID watchlistId) {
        UUID tenantId = TenantContext.getCurrentTenant();
        
        try {
            Watchlist watchlist = watchlistRepository.findById(watchlistId)
                    .orElseThrow(() -> new ResourceNotFoundException("Watchlist", "id", watchlistId));
            
            if (tenantId != null && !watchlist.getTenant().getId().equals(tenantId)) {
                return ApiResponse.forbidden("Access denied");
            }
            
            return ApiResponse.success(mapToResponse(watchlist));
        } catch (ResourceNotFoundException e) {
            return ApiResponse.notFound(e.getMessage());
        } catch (Exception e) {
            return ApiResponse.internalError("Failed to retrieve watchlist entry: " + e.getMessage());
        }
    }

    @Transactional
    public ApiResponse<WatchlistDTO.Response> updateWatchlistEntry(UUID watchlistId, WatchlistDTO.UpdateRequest request) {
        UUID tenantId = TenantContext.getCurrentTenant();
        
        try {
            Watchlist watchlist = watchlistRepository.findById(watchlistId)
                    .orElseThrow(() -> new ResourceNotFoundException("Watchlist", "id", watchlistId));
            
            if (tenantId != null && !watchlist.getTenant().getId().equals(tenantId)) {
                return ApiResponse.forbidden("Access denied");
            }

            if (request.getFullName() != null) {
                watchlist.setFullName(request.getFullName());
            }
            if (request.getReason() != null) {
                watchlist.setReason(request.getReason());
            }
            if (request.getRiskLevel() != null) {
                watchlist.setRiskLevel(Watchlist.RiskLevel.valueOf(request.getRiskLevel()));
            }
            if (request.getFaceEmbeddingId() != null) {
                watchlist.setFaceEmbeddingId(request.getFaceEmbeddingId());
            }
            if (request.getIsActive() != null) {
                watchlist.setIsActive(request.getIsActive());
            }

            Watchlist updatedWatchlist = watchlistRepository.save(watchlist);
            return ApiResponse.success("Watchlist entry updated successfully", mapToResponse(updatedWatchlist));
        } catch (ResourceNotFoundException e) {
            return ApiResponse.notFound(e.getMessage());
        } catch (IllegalArgumentException e) {
            return ApiResponse.badRequest("Invalid risk level value");
        } catch (Exception e) {
            return ApiResponse.internalError("Failed to update watchlist entry: " + e.getMessage());
        }
    }

    @Transactional
    public ApiResponse<Void> deleteWatchlistEntry(UUID watchlistId) {
        UUID tenantId = TenantContext.getCurrentTenant();
        
        try {
            Watchlist watchlist = watchlistRepository.findById(watchlistId)
                    .orElseThrow(() -> new ResourceNotFoundException("Watchlist", "id", watchlistId));
            
            if (tenantId != null && !watchlist.getTenant().getId().equals(tenantId)) {
                return ApiResponse.forbidden("Access denied");
            }

            watchlist.setIsActive(false);
            watchlistRepository.save(watchlist);
            
            return ApiResponse.success("Watchlist entry deactivated successfully", null);
        } catch (ResourceNotFoundException e) {
            return ApiResponse.notFound(e.getMessage());
        } catch (Exception e) {
            return ApiResponse.internalError("Failed to delete watchlist entry: " + e.getMessage());
        }
    }

    @Transactional(readOnly = true)
    public ApiResponse<List<WatchlistDTO.Response>> getActiveWatchlistEntries() {
        UUID tenantId = TenantContext.getCurrentTenant();
        
        if (tenantId == null) {
            return ApiResponse.badRequest("Tenant context is required");
        }

        try {
            List<Watchlist> entries = watchlistRepository.findByTenantIdAndIsActive(tenantId, true);
            List<WatchlistDTO.Response> responses = entries.stream()
                    .map(this::mapToResponse)
                    .collect(Collectors.toList());
            return ApiResponse.success(responses);
        } catch (Exception e) {
            return ApiResponse.internalError("Failed to retrieve watchlist: " + e.getMessage());
        }
    }

    @Transactional(readOnly = true)
    public ApiResponse<List<WatchlistDTO.Response>> getWatchlistByRiskLevel(String riskLevel) {
        UUID tenantId = TenantContext.getCurrentTenant();
        
        if (tenantId == null) {
            return ApiResponse.badRequest("Tenant context is required");
        }

        try {
            Watchlist.RiskLevel level = Watchlist.RiskLevel.valueOf(riskLevel);
            List<Watchlist> entries = watchlistRepository.findByTenantIdAndRiskLevel(tenantId, level);
            List<WatchlistDTO.Response> responses = entries.stream()
                    .map(this::mapToResponse)
                    .collect(Collectors.toList());
            return ApiResponse.success(responses);
        } catch (IllegalArgumentException e) {
            return ApiResponse.badRequest("Invalid risk level value");
        } catch (Exception e) {
            return ApiResponse.internalError("Failed to retrieve watchlist: " + e.getMessage());
        }
    }

    @Transactional(readOnly = true)
    public ApiResponse<WatchlistDTO.StatisticsResponse> getWatchlistStatistics() {
        UUID tenantId = TenantContext.getCurrentTenant();
        
        if (tenantId == null) {
            return ApiResponse.badRequest("Tenant context is required");
        }

        try {
            long totalEntries = watchlistRepository.countByTenantId(tenantId);
            long activeEntries = watchlistRepository.countByTenantIdAndIsActive(tenantId, true);
            long inactiveEntries = watchlistRepository.countByTenantIdAndIsActive(tenantId, false);

            long criticalRisk = watchlistRepository.countByTenantIdAndRiskLevel(tenantId, Watchlist.RiskLevel.CRITICAL);
            long highRisk = watchlistRepository.countByTenantIdAndRiskLevel(tenantId, Watchlist.RiskLevel.HIGH);
            long mediumRisk = watchlistRepository.countByTenantIdAndRiskLevel(tenantId, Watchlist.RiskLevel.MEDIUM);
            long lowRisk = watchlistRepository.countByTenantIdAndRiskLevel(tenantId, Watchlist.RiskLevel.LOW);

            WatchlistDTO.StatisticsResponse statistics = WatchlistDTO.StatisticsResponse.builder()
                    .totalEntries(totalEntries)
                    .activeEntries(activeEntries)
                    .inactiveEntries(inactiveEntries)
                    .criticalRisk(criticalRisk)
                    .highRisk(highRisk)
                    .mediumRisk(mediumRisk)
                    .lowRisk(lowRisk)
                    .build();

            return ApiResponse.success(statistics);
        } catch (Exception e) {
            return ApiResponse.internalError("Failed to retrieve statistics: " + e.getMessage());
        }
    }

    @Transactional(readOnly = true)
    public ApiResponse<WatchlistDTO.Response> findByFaceEmbeddingId(String faceEmbeddingId) {
        UUID tenantId = TenantContext.getCurrentTenant();
        
        try {
            Watchlist watchlist = watchlistRepository.findByFaceEmbeddingId(faceEmbeddingId)
                    .orElseThrow(() -> new ResourceNotFoundException("Watchlist", "faceEmbeddingId", faceEmbeddingId));
            
            if (tenantId != null && !watchlist.getTenant().getId().equals(tenantId)) {
                return ApiResponse.forbidden("Access denied");
            }
            
            if (!watchlist.getIsActive()) {
                return ApiResponse.badRequest("Watchlist entry is not active");
            }
            
            return ApiResponse.success(mapToResponse(watchlist));
        } catch (ResourceNotFoundException e) {
            return ApiResponse.notFound(e.getMessage());
        } catch (Exception e) {
            return ApiResponse.internalError("Failed to retrieve watchlist entry: " + e.getMessage());
        }
    }

    private UUID getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof UserPrincipal) {
            return ((UserPrincipal) authentication.getPrincipal()).getId();
        }
        return null;
    }

    private WatchlistDTO.Response mapToResponse(Watchlist watchlist) {
        return WatchlistDTO.Response.builder()
                .watchlistId(watchlist.getId())
                .tenantId(watchlist.getTenant() != null ? watchlist.getTenant().getId() : null)
                .tenantName(watchlist.getTenant() != null ? watchlist.getTenant().getName() : null)
                .fullName(watchlist.getFullName())
                .reason(watchlist.getReason())
                .riskLevel(watchlist.getRiskLevel().name())
                .faceEmbeddingId(watchlist.getFaceEmbeddingId())
                .isActive(watchlist.getIsActive())
                .createdById(watchlist.getCreatedById())
                .createdByName(watchlist.getCreatedBy() != null ? watchlist.getCreatedBy().getFullName() : null)
                .createdAt(watchlist.getCreatedAt())
                .updatedAt(watchlist.getUpdatedAt())
                .build();
    }
}
