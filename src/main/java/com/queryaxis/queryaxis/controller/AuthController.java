package com.queryaxis.queryaxis.controller;

import com.queryaxis.queryaxis.dto.RegisterOrganizationRequest;
import com.queryaxis.queryaxis.dto.RegisterOrganizationResponse;
import com.queryaxis.queryaxis.service.OrganizationRegistrationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final OrganizationRegistrationService organizationRegistrationService;

    @PostMapping("/register")
    public ResponseEntity<RegisterOrganizationResponse> register(
            @Valid @RequestBody RegisterOrganizationRequest request
    ) {
        RegisterOrganizationResponse response = organizationRegistrationService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}