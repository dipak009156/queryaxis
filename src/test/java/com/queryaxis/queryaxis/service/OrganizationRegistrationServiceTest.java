package com.queryaxis.queryaxis.service;

import com.queryaxis.queryaxis.dto.RegisterOrganizationRequest;
import com.queryaxis.queryaxis.dto.RegisterOrganizationResponse;
import com.queryaxis.queryaxis.model.Role;
import com.queryaxis.queryaxis.model.Tenant;
import com.queryaxis.queryaxis.model.User;
import com.queryaxis.queryaxis.model.UserStatus;
import com.queryaxis.queryaxis.repository.TenantRepository;
import com.queryaxis.queryaxis.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.support.TransactionCallback;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrganizationRegistrationServiceTest {

    @Mock
    private TenantRepository tenantRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private OrganizationCodeGenerator organizationCodeGenerator;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private TransactionTemplate transactionTemplate;

    @InjectMocks
    private OrganizationRegistrationService registrationService;

    @Test
    void register_createsTenantAndActiveAdminOwnerInThreeSteps() {
        RegisterOrganizationRequest request = new RegisterOrganizationRequest(
                "  Mountain View University  ",
                "  Alice Smith  ",
                "Alice@MVU.EDU",
                "StrongPass123"
        );

        UUID tenantId = UUID.randomUUID();
        UUID ownerId = UUID.randomUUID();
        Instant createdAt = Instant.now();
        List<UUID> capturedOwnerIdsOnTenantSaves = new ArrayList<>();
        List<User> capturedUsers = new ArrayList<>();

        when(passwordEncoder.encode("StrongPass123")).thenReturn("$2a$10$hashedPassword");
        when(organizationCodeGenerator.generate("Mountain View University")).thenReturn("MVU-K7X9P2");
        when(tenantRepository.existsByOrganizationCode("MVU-K7X9P2")).thenReturn(false);
        stubTransactionTemplateSuccess();

        when(tenantRepository.saveAndFlush(any(Tenant.class))).thenAnswer(invocation -> {
            Tenant t = invocation.getArgument(0);
            capturedOwnerIdsOnTenantSaves.add(t.getOwnerUserId());
            if (t.getId() == null) {
                t.setId(tenantId);
                t.setCreatedAt(createdAt);
            }
            return t;
        });

        when(userRepository.saveAndFlush(any(User.class))).thenAnswer(invocation -> {
            User u = invocation.getArgument(0);
            u.setId(ownerId);
            capturedUsers.add(u);
            return u;
        });

        RegisterOrganizationResponse response = registrationService.register(request);

        assertThat(capturedOwnerIdsOnTenantSaves).containsExactly(null, ownerId);

        User savedOwner = capturedUsers.getFirst();
        assertThat(savedOwner.getFullName()).isEqualTo("Alice Smith");
        assertThat(savedOwner.getEmail()).isEqualTo("alice@mvu.edu");
        assertThat(savedOwner.getPasswordHash()).isEqualTo("$2a$10$hashedPassword");
        assertThat(savedOwner.getRole()).isEqualTo(Role.ADMIN);
        assertThat(savedOwner.getStatus()).isEqualTo(UserStatus.ACTIVE);
        assertThat(savedOwner.isEmailVerified()).isFalse();
        assertThat(savedOwner.isMustChangePassword()).isFalse();

        assertThat(response.tenantId()).isEqualTo(tenantId);
        assertThat(response.organizationName()).isEqualTo("Mountain View University");
        assertThat(response.organizationCode()).isEqualTo("MVU-K7X9P2");
        assertThat(response.ownerUserId()).isEqualTo(ownerId);
        assertThat(response.ownerEmail()).isEqualTo("alice@mvu.edu");
        assertThat(response.role()).isEqualTo(Role.ADMIN);
        assertThat(response.status()).isEqualTo(UserStatus.ACTIVE);
    }

    @Test
    void register_retriesWhenOrganizationCodeAlreadyExists() {
        RegisterOrganizationRequest request = new RegisterOrganizationRequest(
                "Acme Corp",
                "Bob Jones",
                "bob@acme.com",
                "StrongPass123"
        );

        when(passwordEncoder.encode("StrongPass123")).thenReturn("$2a$10$hash");
        when(organizationCodeGenerator.generate("Acme Corp")).thenReturn("AC-111111", "AC-222222");
        when(tenantRepository.existsByOrganizationCode("AC-111111")).thenReturn(true);
        when(tenantRepository.existsByOrganizationCode("AC-222222")).thenReturn(false);
        stubTransactionTemplateSuccess();
        stubSuccessfulSaves();

        RegisterOrganizationResponse response = registrationService.register(request);

        assertThat(response.organizationCode()).isEqualTo("AC-222222");
        verify(transactionTemplate, times(1)).execute(any());
    }

    @Test
    void register_retriesWhenUniqueConstraintRaceOccurs() {
        RegisterOrganizationRequest request = new RegisterOrganizationRequest(
                "Acme Corp",
                "Bob Jones",
                "bob@acme.com",
                "StrongPass123"
        );

        when(passwordEncoder.encode("StrongPass123")).thenReturn("$2a$10$hash");
        when(organizationCodeGenerator.generate("Acme Corp")).thenReturn("AC-111111", "AC-222222");
        when(tenantRepository.existsByOrganizationCode(anyString())).thenReturn(false);

        when(transactionTemplate.execute(any()))
                .thenThrow(new DataIntegrityViolationException("duplicate organization_code"))
                .thenAnswer(invocation ->
                        invocation.<TransactionCallback<RegisterOrganizationResponse>>getArgument(0).doInTransaction(null));
        stubSuccessfulSaves();

        RegisterOrganizationResponse response = registrationService.register(request);

        assertThat(response.organizationCode()).isEqualTo("AC-222222");
        verify(transactionTemplate, times(2)).execute(any());
    }

    @Test
    void register_throwsAfterMaxCollisionAttemptsExhausted() {
        RegisterOrganizationRequest request = new RegisterOrganizationRequest(
                "Acme Corp",
                "Bob Jones",
                "bob@acme.com",
                "StrongPass123"
        );

        when(passwordEncoder.encode("StrongPass123")).thenReturn("$2a$10$hash");
        when(organizationCodeGenerator.generate("Acme Corp")).thenReturn("AC-111111");
        when(tenantRepository.existsByOrganizationCode("AC-111111")).thenReturn(true);

        assertThatThrownBy(() -> registrationService.register(request))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("5 attempts");

        verify(organizationCodeGenerator, times(5)).generate("Acme Corp");
        verifyNoInteractions(transactionTemplate);
    }

    private void stubTransactionTemplateSuccess() {
        when(transactionTemplate.execute(any())).thenAnswer(invocation ->
                invocation.<TransactionCallback<RegisterOrganizationResponse>>getArgument(0).doInTransaction(null));
    }

    private void stubSuccessfulSaves() {
        UUID tenantId = UUID.randomUUID();
        UUID ownerId = UUID.randomUUID();
        when(tenantRepository.saveAndFlush(any(Tenant.class))).thenAnswer(invocation -> {
            Tenant t = invocation.getArgument(0);
            if (t.getId() == null) {
                t.setId(tenantId);
                t.setCreatedAt(Instant.now());
            }
            return t;
        });
        when(userRepository.saveAndFlush(any(User.class))).thenAnswer(invocation -> {
            User u = invocation.getArgument(0);
            u.setId(ownerId);
            return u;
        });
    }
}