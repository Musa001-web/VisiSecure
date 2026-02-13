package com.visisecure.service;

import com.visisecure.dto.ApiResponse;
import com.visisecure.dto.StaffDTO;
import com.visisecure.entity.Role;
import com.visisecure.entity.Staff;
import com.visisecure.entity.Tenant;
import com.visisecure.entity.User;
import com.visisecure.exception.ResourceNotFoundException;
import com.visisecure.repository.StaffRepository;
import com.visisecure.repository.TenantRepository;
import com.visisecure.repository.UserRepository;
import com.visisecure.util.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StaffService {

    private final StaffRepository staffRepository;
    private final UserRepository userRepository;
    private final TenantRepository tenantRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public ApiResponse<StaffDTO.Response> createStaff(StaffDTO.CreateRequest request) {
        UUID tenantId = TenantContext.getCurrentTenant();
        
        if (tenantId == null) {
            return ApiResponse.badRequest("Tenant context is required");
        }

        try {
            Tenant tenant = tenantRepository.findById(tenantId)
                    .orElseThrow(() -> new ResourceNotFoundException("Tenant", "id", tenantId));

            if (userRepository.existsByEmailAndTenantId(request.getEmail(), tenantId)) {
                return ApiResponse.badRequest("Email already registered for this tenant");
            }

            if (request.getEmployeeId() != null && staffRepository.existsByEmployeeId(request.getEmployeeId())) {
                return ApiResponse.badRequest("Employee ID already exists");
            }

            User user = User.builder()
                    .fullName(request.getFullName())
                    .email(request.getEmail())
                    .password(passwordEncoder.encode(request.getPassword()))
                    .phone(request.getPhone())
                    .tenant(tenant)
                    .role(Role.STAFF)
                    .build();

            User savedUser = userRepository.save(user);

            Staff staff = Staff.builder()
                    .user(savedUser)
                    .employeeId(request.getEmployeeId())
                    .department(request.getDepartment())
                    .position(request.getPosition())
                    .hireDate(request.getHireDate())
                    .faceEnrollmentStatus(Staff.FaceEnrollmentStatus.PENDING)
                    .build();

            Staff savedStaff = staffRepository.save(staff);

            return ApiResponse.created(mapToResponse(savedStaff));
        } catch (ResourceNotFoundException e) {
            return ApiResponse.notFound(e.getMessage());
        } catch (Exception e) {
            return ApiResponse.internalError("Failed to create staff: " + e.getMessage());
        }
    }

    @Transactional(readOnly = true)
    public ApiResponse<List<StaffDTO.Response>> getAllStaff() {
        UUID tenantId = TenantContext.getCurrentTenant();
        
        if (tenantId == null) {
            return ApiResponse.badRequest("Tenant context is required");
        }

        try {
            List<Staff> staffList = staffRepository.findAllByTenantId(tenantId);
            List<StaffDTO.Response> responses = staffList.stream()
                    .map(this::mapToResponse)
                    .collect(Collectors.toList());
            return ApiResponse.success(responses);
        } catch (Exception e) {
            return ApiResponse.internalError("Failed to retrieve staff: " + e.getMessage());
        }
    }

    @Transactional(readOnly = true)
    public ApiResponse<StaffDTO.Response> getStaffById(UUID staffId) {
        UUID tenantId = TenantContext.getCurrentTenant();
        
        try {
            Staff staff = staffRepository.findById(staffId)
                    .orElseThrow(() -> new ResourceNotFoundException("Staff", "id", staffId));
            
            if (tenantId != null && !staff.getUser().getTenant().getId().equals(tenantId)) {
                return ApiResponse.forbidden("Access denied");
            }
            
            return ApiResponse.success(mapToResponse(staff));
        } catch (ResourceNotFoundException e) {
            return ApiResponse.notFound(e.getMessage());
        } catch (Exception e) {
            return ApiResponse.internalError("Failed to retrieve staff: " + e.getMessage());
        }
    }

    @Transactional
    public ApiResponse<StaffDTO.Response> updateStaff(UUID staffId, StaffDTO.UpdateRequest request) {
        UUID tenantId = TenantContext.getCurrentTenant();
        
        try {
            Staff staff = staffRepository.findById(staffId)
                    .orElseThrow(() -> new ResourceNotFoundException("Staff", "id", staffId));
            
            if (tenantId != null && !staff.getUser().getTenant().getId().equals(tenantId)) {
                return ApiResponse.forbidden("Access denied");
            }

            User user = staff.getUser();
            
            if (request.getFullName() != null) {
                user.setFullName(request.getFullName());
            }
            if (request.getPhone() != null) {
                user.setPhone(request.getPhone());
            }
            if (request.getEmployeeId() != null) {
                staff.setEmployeeId(request.getEmployeeId());
            }
            if (request.getDepartment() != null) {
                staff.setDepartment(request.getDepartment());
            }
            if (request.getPosition() != null) {
                staff.setPosition(request.getPosition());
            }
            if (request.getFaceEnrollmentStatus() != null) {
                staff.setFaceEnrollmentStatus(Staff.FaceEnrollmentStatus.valueOf(request.getFaceEnrollmentStatus()));
            }

            userRepository.save(user);
            Staff updatedStaff = staffRepository.save(staff);
            
            return ApiResponse.success("Staff updated successfully", mapToResponse(updatedStaff));
        } catch (ResourceNotFoundException e) {
            return ApiResponse.notFound(e.getMessage());
        } catch (Exception e) {
            return ApiResponse.internalError("Failed to update staff: " + e.getMessage());
        }
    }

    @Transactional
    public ApiResponse<Void> deleteStaff(UUID staffId) {
        UUID tenantId = TenantContext.getCurrentTenant();
        
        try {
            Staff staff = staffRepository.findById(staffId)
                    .orElseThrow(() -> new ResourceNotFoundException("Staff", "id", staffId));
            
            if (tenantId != null && !staff.getUser().getTenant().getId().equals(tenantId)) {
                return ApiResponse.forbidden("Access denied");
            }

            User user = staff.getUser();
            user.setStatus(User.UserStatus.INACTIVE);
            userRepository.save(user);
            
            return ApiResponse.success("Staff deleted successfully", null);
        } catch (ResourceNotFoundException e) {
            return ApiResponse.notFound(e.getMessage());
        } catch (Exception e) {
            return ApiResponse.internalError("Failed to delete staff: " + e.getMessage());
        }
    }

    @Transactional(readOnly = true)
    public ApiResponse<List<StaffDTO.Response>> getStaffByEnrollmentStatus(String status) {
        UUID tenantId = TenantContext.getCurrentTenant();
        
        if (tenantId == null) {
            return ApiResponse.badRequest("Tenant context is required");
        }

        try {
            Staff.FaceEnrollmentStatus enrollmentStatus = Staff.FaceEnrollmentStatus.valueOf(status);
            List<Staff> staffList = staffRepository.findByTenantIdAndFaceEnrollmentStatus(tenantId, enrollmentStatus);
            List<StaffDTO.Response> responses = staffList.stream()
                    .map(this::mapToResponse)
                    .collect(Collectors.toList());
            return ApiResponse.success(responses);
        } catch (IllegalArgumentException e) {
            return ApiResponse.badRequest("Invalid enrollment status");
        } catch (Exception e) {
            return ApiResponse.internalError("Failed to retrieve staff: " + e.getMessage());
        }
    }

    private StaffDTO.Response mapToResponse(Staff staff) {
        User user = staff.getUser();
        return StaffDTO.Response.builder()
                .staffId(staff.getId())
                .userId(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .role(user.getRole().name())
                .employeeId(staff.getEmployeeId())
                .department(staff.getDepartment())
                .position(staff.getPosition())
                .hireDate(staff.getHireDate())
                .faceEnrollmentStatus(staff.getFaceEnrollmentStatus().name())
                .faceEmbeddingId(staff.getFaceEmbeddingId())
                .status(user.getStatus().name())
                .tenantId(user.getTenant() != null ? user.getTenant().getId() : null)
                .tenantName(user.getTenant() != null ? user.getTenant().getName() : null)
                .build();
    }
}
