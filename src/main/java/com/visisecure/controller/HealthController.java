package com.visisecure.controller;

import com.visisecure.dto.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class HealthController {

    @GetMapping("/health")
    public ResponseEntity<ApiResponse<Map<String, Object>>> health() {
        ApiResponse<Map<String, Object>> response = ApiResponse.success(Map.of(
                "status", "UP",
                "service", "VisiSecure API",
                "version", "1.0.0"
        ));
        return ResponseEntity.ok(response);
    }
}
