package com.visisecure.controller;

import com.visisecure.dto.ApiResponse;
import com.visisecure.dto.AuthRequest;
import com.visisecure.dto.LoginData;
import com.visisecure.dto.UserData;
import com.visisecure.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginData>> login(@Valid @RequestBody AuthRequest.LoginRequest loginRequest) {
        return ResponseEntity.ok(authService.login(loginRequest.getEmail(), loginRequest.getPassword()));
    }

    @PostMapping("/register")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ESTATE_ADMIN')")
    public ResponseEntity<ApiResponse<UserData>> register(
            @Valid @RequestBody AuthRequest.RegisterRequest registerRequest) {
        return ResponseEntity.ok(authService.registerUser(registerRequest));
    }

    @PostMapping("/register/super-admin")
    public ResponseEntity<ApiResponse<UserData>> registerSuperAdmin(
            @Valid @RequestBody AuthRequest.RegisterRequest registerRequest) {
        return ResponseEntity.ok(authService.registerSuperAdmin(registerRequest));
    }
}
