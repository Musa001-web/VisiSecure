package com.visisecure.service;

import com.visisecure.dto.ApiResponse;
import com.visisecure.dto.TenantDTO;
import com.visisecure.entity.Tenant;
import com.visisecure.exception.ResourceNotFoundException;
import com.visisecure.repository.TenantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TenantService {

    private final TenantRepository tenantRepository;

    @Transactional
    public ApiResponse<Tenant> createTenant(TenantDTO.CreateRequest request) {
        if (tenantRepository.existsBySubdomain(request.getSubdomain())) {
            return ApiResponse.badRequest("Subdomain already exists");
        }

        if (tenantRepository.existsByName(request.getName())) {
            return ApiResponse.badRequest("Tenant name already exists");
        }

        try {
            Tenant tenant = Tenant.builder()
                    .name(request.getName())
                    .subdomain(request.getSubdomain())
                    .address(request.getAddress())
                    .contactEmail(request.getContactEmail())
                    .contactPhone(request.getContactPhone())
                    .build();

            Tenant savedTenant = tenantRepository.save(tenant);
            return ApiResponse.created(savedTenant);
        } catch (Exception e) {
            return ApiResponse.internalError("Failed to create tenant: " + e.getMessage());
        }
    }

    @Transactional(readOnly = true)
    public ApiResponse<List<Tenant>> getAllTenants() {
        try {
            List<Tenant> tenants = tenantRepository.findAll();
            return ApiResponse.success(tenants);
        } catch (Exception e) {
            return ApiResponse.internalError("Failed to retrieve tenants: " + e.getMessage());
        }
    }

    @Transactional(readOnly = true)
    public ApiResponse<Tenant> getTenantById(UUID id) {
        try {
            Tenant tenant = tenantRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Tenant", "id", id));
            return ApiResponse.success(tenant);
        } catch (ResourceNotFoundException e) {
            return ApiResponse.notFound(e.getMessage());
        } catch (Exception e) {
            return ApiResponse.internalError("Failed to retrieve tenant: " + e.getMessage());
        }
    }

    @Transactional(readOnly = true)
    public ApiResponse<Tenant> getTenantBySubdomain(String subdomain) {
        try {
            Tenant tenant = tenantRepository.findBySubdomain(subdomain)
                    .orElseThrow(() -> new ResourceNotFoundException("Tenant", "subdomain", subdomain));
            return ApiResponse.success(tenant);
        } catch (ResourceNotFoundException e) {
            return ApiResponse.notFound(e.getMessage());
        } catch (Exception e) {
            return ApiResponse.internalError("Failed to retrieve tenant: " + e.getMessage());
        }
    }

    @Transactional
    public ApiResponse<Tenant> updateTenant(UUID id, TenantDTO.UpdateRequest request) {
        try {
            Tenant tenant = tenantRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Tenant", "id", id));

            if (request.getName() != null) {
                tenant.setName(request.getName());
            }
            if (request.getAddress() != null) {
                tenant.setAddress(request.getAddress());
            }
            if (request.getContactEmail() != null) {
                tenant.setContactEmail(request.getContactEmail());
            }
            if (request.getContactPhone() != null) {
                tenant.setContactPhone(request.getContactPhone());
            }

            Tenant updatedTenant = tenantRepository.save(tenant);
            return ApiResponse.success("Tenant updated successfully", updatedTenant);
        } catch (ResourceNotFoundException e) {
            return ApiResponse.notFound(e.getMessage());
        } catch (Exception e) {
            return ApiResponse.internalError("Failed to update tenant: " + e.getMessage());
        }
    }

    @Transactional
    public ApiResponse<Void> deleteTenant(UUID id) {
        try {
            Tenant tenant = tenantRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Tenant", "id", id));
            tenant.setStatus(Tenant.TenantStatus.INACTIVE);
            tenantRepository.save(tenant);
            return ApiResponse.success("Tenant deleted successfully", null);
        } catch (ResourceNotFoundException e) {
            return ApiResponse.notFound(e.getMessage());
        } catch (Exception e) {
            return ApiResponse.internalError("Failed to delete tenant: " + e.getMessage());
        }
    }

    @Transactional
    public ApiResponse<Tenant> updateTenantStatus(UUID id, Tenant.TenantStatus status) {
        try {
            Tenant tenant = tenantRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Tenant", "id", id));
            tenant.setStatus(status);
            Tenant updatedTenant = tenantRepository.save(tenant);
            return ApiResponse.success("Tenant status updated successfully", updatedTenant);
        } catch (ResourceNotFoundException e) {
            return ApiResponse.notFound(e.getMessage());
        } catch (Exception e) {
            return ApiResponse.internalError("Failed to update tenant status: " + e.getMessage());
        }
    }
}
