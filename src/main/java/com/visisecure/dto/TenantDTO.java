package com.visisecure.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

public class TenantDTO {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreateRequest {
        @NotBlank(message = "Tenant name is required")
        @Size(max = 100, message = "Name must not exceed 100 characters")
        private String name;

        @NotBlank(message = "Subdomain is required")
        @Size(max = 50, message = "Subdomain must not exceed 50 characters")
        private String subdomain;

        private String address;

        @Email(message = "Contact email should be valid")
        private String contactEmail;

        private String contactPhone;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UpdateRequest {
        @Size(max = 100, message = "Name must not exceed 100 characters")
        private String name;

        private String address;

        @Email(message = "Contact email should be valid")
        private String contactEmail;

        private String contactPhone;
    }
}
