package com.queryaxis.queryaxis.controller;

import com.queryaxis.queryaxis.dto.RegisterOrganizationResponse;
import com.queryaxis.queryaxis.model.Role;
import com.queryaxis.queryaxis.model.UserStatus;
import com.queryaxis.queryaxis.security.SecurityConfig;
import com.queryaxis.queryaxis.service.OrganizationRegistrationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthController.class)
@Import(SecurityConfig.class)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private OrganizationRegistrationService organizationRegistrationService;

    @Test
    void register_returns201WhenRequestIsValid() throws Exception {
        UUID tenantId = UUID.randomUUID();
        UUID ownerId = UUID.randomUUID();
        RegisterOrganizationResponse response = new RegisterOrganizationResponse(
                tenantId,
                "Mountain View University",
                "MVU-K7X9P2",
                ownerId,
                "Alice Smith",
                "alice@mvu.edu",
                Role.ADMIN,
                UserStatus.ACTIVE,
                Instant.now()
        );
        when(organizationRegistrationService.register(any())).thenReturn(response);

        String requestJson = """
                {
                  "organizationName": "Mountain View University",
                  "adminFullName": "Alice Smith",
                  "adminEmail": "alice@mvu.edu",
                  "password": "StrongPassword123"
                }
                """;

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tenantId").value(tenantId.toString()))
                .andExpect(jsonPath("$.organizationCode").value("MVU-K7X9P2"))
                .andExpect(jsonPath("$.ownerEmail").value("alice@mvu.edu"))
                .andExpect(jsonPath("$.role").value("ADMIN"))
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test
    void register_returns400WithFieldErrorsWhenInvalid() throws Exception {
        String invalidJson = """
                {
                  "organizationName": "",
                  "adminFullName": "A",
                  "adminEmail": "not-an-email",
                  "password": "short"
                }
                """;

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.fieldErrors.organizationName").exists())
                .andExpect(jsonPath("$.fieldErrors.adminFullName").exists())
                .andExpect(jsonPath("$.fieldErrors.adminEmail").exists())
                .andExpect(jsonPath("$.fieldErrors.password").exists());

        verifyNoInteractions(organizationRegistrationService);
    }

    @Test
    void register_returns400WhenJsonIsMalformed() throws Exception {
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{broken json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Malformed JSON request body"));

        verifyNoInteractions(organizationRegistrationService);
    }
}