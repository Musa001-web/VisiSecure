package com.visisecure.service;

import com.visisecure.dto.ApiResponse;
import com.visisecure.dto.VisitorDTO;
import com.visisecure.entity.Tenant;
import com.visisecure.entity.User;
import com.visisecure.entity.Visitor;
import com.visisecure.exception.ResourceNotFoundException;
import com.visisecure.repository.TenantRepository;
import com.visisecure.repository.UserRepository;
import com.visisecure.repository.VisitorRepository;
import com.visisecure.util.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class VisitorService {

    private final VisitorRepository visitorRepository;
    private final UserRepository userRepository;
    private final TenantRepository tenantRepository;

    @Transactional
    public ApiResponse<VisitorDTO.Response> createVisitor(VisitorDTO.CreateRequest request) {
        UUID tenantId = TenantContext.getCurrentTenant();
        
        if (tenantId == null) {
            return ApiResponse.badRequest("Tenant context is required");
        }

        try {
            Tenant tenant = tenantRepository.findById(tenantId)
                    .orElseThrow(() -> new ResourceNotFoundException("Tenant", "id", tenantId));

            User host = userRepository.findById(request.getHostId())
                    .orElseThrow(() -> new ResourceNotFoundException("Host", "id", request.getHostId()));

            // Generate enrollment link
            String enrollmentLink = UUID.randomUUID().toString();
            LocalDateTime linkExpiration = request.getValidUntil();

            Visitor visitor = Visitor.builder()
                    .fullName(request.getFullName())
                    .email(request.getEmail())
                    .phone(request.getPhone())
                    .tenant(tenant)
                    .host(host)
                    .visitDate(request.getVisitDate())
                    .validUntil(request.getValidUntil())
                    .purpose(request.getPurpose())
                    .status(Visitor.VisitorStatus.PENDING)
                    .faceEnrollmentStatus(Visitor.FaceEnrollmentStatus.PENDING)
                    .enrollmentLink(enrollmentLink)
                    .enrollmentLinkExpiresAt(linkExpiration)
                    .build();

            Visitor savedVisitor = visitorRepository.save(visitor);
            return ApiResponse.created(mapToResponse(savedVisitor));
        } catch (ResourceNotFoundException e) {
            return ApiResponse.notFound(e.getMessage());
        } catch (Exception e) {
            return ApiResponse.internalError("Failed to create visitor: " + e.getMessage());
        }
    }

    @Transactional(readOnly = true)
    public ApiResponse<List<VisitorDTO.Response>> getAllVisitors() {
        UUID tenantId = TenantContext.getCurrentTenant();
        
        if (tenantId == null) {
            return ApiResponse.badRequest("Tenant context is required");
        }

        try {
            List<Visitor> visitors = visitorRepository.findByTenantId(tenantId);
            List<VisitorDTO.Response> responses = visitors.stream()
                    .map(this::mapToResponse)
                    .collect(Collectors.toList());
            return ApiResponse.success(responses);
        } catch (Exception e) {
            return ApiResponse.internalError("Failed to retrieve visitors: " + e.getMessage());
        }
    }

    @Transactional(readOnly = true)
    public ApiResponse<VisitorDTO.Response> getVisitorById(UUID visitorId) {
        UUID tenantId = TenantContext.getCurrentTenant();
        
        try {
            Visitor visitor = visitorRepository.findById(visitorId)
                    .orElseThrow(() -> new ResourceNotFoundException("Visitor", "id", visitorId));
            
            if (tenantId != null && !visitor.getTenant().getId().equals(tenantId)) {
                return ApiResponse.forbidden("Access denied");
            }
            
            return ApiResponse.success(mapToResponse(visitor));
        } catch (ResourceNotFoundException e) {
            return ApiResponse.notFound(e.getMessage());
        } catch (Exception e) {
            return ApiResponse.internalError("Failed to retrieve visitor: " + e.getMessage());
        }
    }

    @Transactional
    public ApiResponse<VisitorDTO.Response> updateVisitor(UUID visitorId, VisitorDTO.UpdateRequest request) {
        UUID tenantId = TenantContext.getCurrentTenant();
        
        try {
            Visitor visitor = visitorRepository.findById(visitorId)
                    .orElseThrow(() -> new ResourceNotFoundException("Visitor", "id", visitorId));
            
            if (tenantId != null && !visitor.getTenant().getId().equals(tenantId)) {
                return ApiResponse.forbidden("Access denied");
            }

            if (request.getFullName() != null) {
                visitor.setFullName(request.getFullName());
            }
            if (request.getEmail() != null) {
                visitor.setEmail(request.getEmail());
            }
            if (request.getPhone() != null) {
                visitor.setPhone(request.getPhone());
            }
            if (request.getVisitDate() != null) {
                visitor.setVisitDate(request.getVisitDate());
            }
            if (request.getValidUntil() != null) {
                visitor.setValidUntil(request.getValidUntil());
            }
            if (request.getPurpose() != null) {
                visitor.setPurpose(request.getPurpose());
            }
            if (request.getStatus() != null) {
                visitor.setStatus(Visitor.VisitorStatus.valueOf(request.getStatus()));
            }

            Visitor updatedVisitor = visitorRepository.save(visitor);
            return ApiResponse.success("Visitor updated successfully", mapToResponse(updatedVisitor));
        } catch (ResourceNotFoundException e) {
            return ApiResponse.notFound(e.getMessage());
        } catch (IllegalArgumentException e) {
            return ApiResponse.badRequest("Invalid status value");
        } catch (Exception e) {
            return ApiResponse.internalError("Failed to update visitor: " + e.getMessage());
        }
    }

    @Transactional
    public ApiResponse<Void> deleteVisitor(UUID visitorId) {
        UUID tenantId = TenantContext.getCurrentTenant();
        
        try {
            Visitor visitor = visitorRepository.findById(visitorId)
                    .orElseThrow(() -> new ResourceNotFoundException("Visitor", "id", visitorId));
            
            if (tenantId != null && !visitor.getTenant().getId().equals(tenantId)) {
                return ApiResponse.forbidden("Access denied");
            }

            visitor.setStatus(Visitor.VisitorStatus.EXPIRED);
            visitorRepository.save(visitor);
            
            return ApiResponse.success("Visitor deleted successfully", null);
        } catch (ResourceNotFoundException e) {
            return ApiResponse.notFound(e.getMessage());
        } catch (Exception e) {
            return ApiResponse.internalError("Failed to delete visitor: " + e.getMessage());
        }
    }

    @Transactional(readOnly = true)
    public ApiResponse<List<VisitorDTO.Response>> getVisitorsByStatus(String status) {
        UUID tenantId = TenantContext.getCurrentTenant();
        
        if (tenantId == null) {
            return ApiResponse.badRequest("Tenant context is required");
        }

        try {
            Visitor.VisitorStatus visitorStatus = Visitor.VisitorStatus.valueOf(status);
            List<Visitor> visitors = visitorRepository.findByTenantIdAndStatus(tenantId, visitorStatus);
            List<VisitorDTO.Response> responses = visitors.stream()
                    .map(this::mapToResponse)
                    .collect(Collectors.toList());
            return ApiResponse.success(responses);
        } catch (IllegalArgumentException e) {
            return ApiResponse.badRequest("Invalid status value");
        } catch (Exception e) {
            return ApiResponse.internalError("Failed to retrieve visitors: " + e.getMessage());
        }
    }

    @Transactional(readOnly = true)
    public ApiResponse<List<VisitorDTO.Response>> getVisitorsByDate(LocalDate date) {
        UUID tenantId = TenantContext.getCurrentTenant();
        
        if (tenantId == null) {
            return ApiResponse.badRequest("Tenant context is required");
        }

        try {
            List<Visitor> visitors = visitorRepository.findByTenantIdAndVisitDate(tenantId, date);
            List<VisitorDTO.Response> responses = visitors.stream()
                    .map(this::mapToResponse)
                    .collect(Collectors.toList());
            return ApiResponse.success(responses);
        } catch (Exception e) {
            return ApiResponse.internalError("Failed to retrieve visitors: " + e.getMessage());
        }
    }

    @Transactional
    public ApiResponse<VisitorDTO.Response> checkInVisitor(UUID visitorId) {
        UUID tenantId = TenantContext.getCurrentTenant();
        
        try {
            Visitor visitor = visitorRepository.findById(visitorId)
                    .orElseThrow(() -> new ResourceNotFoundException("Visitor", "id", visitorId));
            
            if (tenantId != null && !visitor.getTenant().getId().equals(tenantId)) {
                return ApiResponse.forbidden("Access denied");
            }

            if (visitor.getStatus() != Visitor.VisitorStatus.APPROVED) {
                return ApiResponse.badRequest("Visitor must be approved before check-in");
            }

            visitor.setStatus(Visitor.VisitorStatus.CHECKED_IN);
            Visitor updatedVisitor = visitorRepository.save(visitor);
            
            return ApiResponse.success("Visitor checked in successfully", mapToResponse(updatedVisitor));
        } catch (ResourceNotFoundException e) {
            return ApiResponse.notFound(e.getMessage());
        } catch (Exception e) {
            return ApiResponse.internalError("Failed to check in visitor: " + e.getMessage());
        }
    }

    @Transactional
    public ApiResponse<VisitorDTO.Response> checkOutVisitor(UUID visitorId) {
        UUID tenantId = TenantContext.getCurrentTenant();
        
        try {
            Visitor visitor = visitorRepository.findById(visitorId)
                    .orElseThrow(() -> new ResourceNotFoundException("Visitor", "id", visitorId));
            
            if (tenantId != null && !visitor.getTenant().getId().equals(tenantId)) {
                return ApiResponse.forbidden("Access denied");
            }

            if (visitor.getStatus() != Visitor.VisitorStatus.CHECKED_IN) {
                return ApiResponse.badRequest("Visitor must be checked in before check-out");
            }

            visitor.setStatus(Visitor.VisitorStatus.CHECKED_OUT);
            Visitor updatedVisitor = visitorRepository.save(visitor);
            
            return ApiResponse.success("Visitor checked out successfully", mapToResponse(updatedVisitor));
        } catch (ResourceNotFoundException e) {
            return ApiResponse.notFound(e.getMessage());
        } catch (Exception e) {
            return ApiResponse.internalError("Failed to check out visitor: " + e.getMessage());
        }
    }

    @Transactional
    public ApiResponse<VisitorDTO.EnrollmentResponse> generateEnrollmentLink(UUID visitorId) {
        UUID tenantId = TenantContext.getCurrentTenant();
        
        try {
            Visitor visitor = visitorRepository.findById(visitorId)
                    .orElseThrow(() -> new ResourceNotFoundException("Visitor", "id", visitorId));
            
            if (tenantId != null && !visitor.getTenant().getId().equals(tenantId)) {
                return ApiResponse.forbidden("Access denied");
            }

            String enrollmentLink = UUID.randomUUID().toString();
            LocalDateTime expiration = LocalDateTime.now().plusDays(7);

            visitor.setEnrollmentLink(enrollmentLink);
            visitor.setEnrollmentLinkExpiresAt(expiration);
            visitor.setFaceEnrollmentStatus(Visitor.FaceEnrollmentStatus.PENDING);
            visitorRepository.save(visitor);

            VisitorDTO.EnrollmentResponse response = VisitorDTO.EnrollmentResponse.builder()
                    .visitorId(visitor.getId())
                    .fullName(visitor.getFullName())
                    .enrollmentLink("/enroll/" + enrollmentLink)
                    .linkExpiresAt(expiration)
                    .message("Enrollment link generated successfully")
                    .build();

            return ApiResponse.success(response);
        } catch (ResourceNotFoundException e) {
            return ApiResponse.notFound(e.getMessage());
        } catch (Exception e) {
            return ApiResponse.internalError("Failed to generate enrollment link: " + e.getMessage());
        }
    }

    private VisitorDTO.Response mapToResponse(Visitor visitor) {
        return VisitorDTO.Response.builder()
                .visitorId(visitor.getId())
                .fullName(visitor.getFullName())
                .email(visitor.getEmail())
                .phone(visitor.getPhone())
                .tenantId(visitor.getTenant().getId())
                .tenantName(visitor.getTenant().getName())
                .hostId(visitor.getHost() != null ? visitor.getHost().getId() : null)
                .hostName(visitor.getHost() != null ? visitor.getHost().getFullName() : null)
                .visitDate(visitor.getVisitDate())
                .validUntil(visitor.getValidUntil())
                .purpose(visitor.getPurpose())
                .faceEnrollmentStatus(visitor.getFaceEnrollmentStatus().name())
                .status(visitor.getStatus().name())
                .enrollmentLink(visitor.getEnrollmentLink())
                .enrollmentLinkExpiresAt(visitor.getEnrollmentLinkExpiresAt())
                .createdAt(visitor.getCreatedAt())
                .build();
    }
}
