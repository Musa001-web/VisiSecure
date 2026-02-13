package com.visisecure.service;

import com.visisecure.dto.ApiResponse;
import com.visisecure.dto.AuthRequest;
import com.visisecure.dto.LoginData;
import com.visisecure.dto.UserData;
import com.visisecure.entity.Role;
import com.visisecure.entity.Tenant;
import com.visisecure.entity.User;
import com.visisecure.exception.ResourceNotFoundException;
import com.visisecure.repository.TenantRepository;
import com.visisecure.repository.UserRepository;
import com.visisecure.security.jwt.JwtTokenProvider;
import com.visisecure.security.jwt.UserPrincipal;
import com.visisecure.util.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final TenantRepository tenantRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider tokenProvider;

    public ApiResponse<LoginData> login(String email, String password) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(email, password)
            );

            SecurityContextHolder.getContext().setAuthentication(authentication);
            String jwt = tokenProvider.generateToken(authentication);

            UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();

            LoginData loginData = LoginData.builder()
                    .token(jwt)
                    .tokenType("Bearer")
                    .userId(userPrincipal.getId())
                    .fullName(userPrincipal.getFullName())
                    .email(userPrincipal.getEmail())
                    .role(userPrincipal.getRole().name())
                    .tenantId(userPrincipal.getTenantId())
                    .tenantName(userPrincipal.getTenantName())
                    .build();

            return ApiResponse.success("Login successful", loginData);
        } catch (AuthenticationException e) {
            return ApiResponse.unauthorized("Invalid email or password");
        }
    }

    @Transactional
    public ApiResponse<UserData> registerUser(AuthRequest.RegisterRequest request) {
        // Check if current user has permission to create users for this tenant
        UUID currentTenantId = TenantContext.getCurrentTenant();

        if (request.getTenantId() != null && !request.getTenantId().equals(currentTenantId)) {
            boolean isSuperAdmin = SecurityContextHolder.getContext().getAuthentication()
                    .getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_SUPER_ADMIN"));

            if (!isSuperAdmin) {
                return ApiResponse.forbidden("Cannot create user for different tenant");
            }
        }

        UUID tenantId = request.getTenantId() != null ? request.getTenantId() : currentTenantId;

        if (tenantId == null) {
            return ApiResponse.badRequest("Tenant ID is required");
        }

        if (userRepository.existsByEmailAndTenantId(request.getEmail(), tenantId)) {
            return ApiResponse.badRequest("Email already registered for this tenant");
        }

        try {
            Tenant tenant = tenantRepository.findById(tenantId)
                    .orElseThrow(() -> new ResourceNotFoundException("Tenant", "id", tenantId));

            User user = User.builder()
                    .fullName(request.getFullName())
                    .email(request.getEmail())
                    .password(passwordEncoder.encode(request.getPassword()))
                    .phone(request.getPhone())
                    .tenant(tenant)
                    .role(Role.STAFF)
                    .build();

            User savedUser = userRepository.save(user);

            UserData userData = UserData.builder()
                    .userId(savedUser.getId())
                    .fullName(savedUser.getFullName())
                    .email(savedUser.getEmail())
                    .role(savedUser.getRole().name())
                    .message("User registered successfully")
                    .build();

            return ApiResponse.created(userData);
        } catch (ResourceNotFoundException e) {
            return ApiResponse.notFound(e.getMessage());
        } catch (Exception e) {
            return ApiResponse.internalError("Failed to register user: " + e.getMessage());
        }
    }

    @Transactional
    public ApiResponse<UserData> registerSuperAdmin(AuthRequest.RegisterRequest request) {
        if (userRepository.count() > 0) {
            boolean isSuperAdmin = SecurityContextHolder.getContext().getAuthentication()
                    .getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_SUPER_ADMIN"));

            if (!isSuperAdmin) {
                return ApiResponse.forbidden("Only SUPER_ADMIN can create new SUPER_ADMIN users");
            }
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            return ApiResponse.badRequest("Email already registered");
        }

        try {
            User user = User.builder()
                    .fullName(request.getFullName())
                    .email(request.getEmail())
                    .password(passwordEncoder.encode(request.getPassword()))
                    .phone(request.getPhone())
                    .role(Role.SUPER_ADMIN)
                    .build();

            User savedUser = userRepository.save(user);

            UserData userData = UserData.builder()
                    .userId(savedUser.getId())
                    .fullName(savedUser.getFullName())
                    .email(savedUser.getEmail())
                    .role(savedUser.getRole().name())
                    .message("Super Admin registered successfully")
                    .build();

            return ApiResponse.created(userData);
        } catch (Exception e) {
            return ApiResponse.internalError("Failed to register Super Admin: " + e.getMessage());
        }
    }

    @Transactional
    public ApiResponse<UserData> registerEstateAdmin(AuthRequest.RegisterRequest request, UUID tenantId) {
        if (userRepository.existsByEmailAndTenantId(request.getEmail(), tenantId)) {
            return ApiResponse.badRequest("Email already registered for this tenant");
        }

        try {
            Tenant tenant = tenantRepository.findById(tenantId)
                    .orElseThrow(() -> new ResourceNotFoundException("Tenant", "id", tenantId));

            User user = User.builder()
                    .fullName(request.getFullName())
                    .email(request.getEmail())
                    .password(passwordEncoder.encode(request.getPassword()))
                    .phone(request.getPhone())
                    .tenant(tenant)
                    .role(Role.ESTATE_ADMIN)
                    .build();

            User savedUser = userRepository.save(user);

            UserData userData = UserData.builder()
                    .userId(savedUser.getId())
                    .fullName(savedUser.getFullName())
                    .email(savedUser.getEmail())
                    .role(savedUser.getRole().name())
                    .message("Estate Admin registered successfully")
                    .build();

            return ApiResponse.created(userData);
        } catch (ResourceNotFoundException e) {
            return ApiResponse.notFound(e.getMessage());
        } catch (Exception e) {
            return ApiResponse.internalError("Failed to register Estate Admin: " + e.getMessage());
        }
    }
}
