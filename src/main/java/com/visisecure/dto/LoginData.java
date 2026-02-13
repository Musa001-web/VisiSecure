package com.visisecure.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class LoginData {
    private String token;
    private String tokenType;
    private UUID userId;
    private String fullName;
    private String email;
    private String role;
    private UUID tenantId;
    private String tenantName;
}
