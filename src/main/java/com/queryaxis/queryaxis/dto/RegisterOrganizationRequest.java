package com.queryaxis.queryaxis.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterOrganizationRequest(

        @NotBlank(message = "Organization name is required")
        @Size(min = 2, max = 150, message = "Organization name must be between 2 and 150 characters")
        String organizationName,

        @NotBlank(message = "Admin full name is required")
        @Size(min = 2, max = 150, message = "Admin full name must be between 2 and 150 characters")
        String adminFullName,

        @NotBlank(message = "Admin email is required")
        @Email(message = "Admin email must be a valid email address")
        @Size(max = 255, message = "Admin email must not exceed 255 characters")
        String adminEmail,

        @NotBlank(message = "Password is required")
        @Size(min = 8, max = 72, message = "Password must be between 8 and 72 characters")
        String password
) {
}