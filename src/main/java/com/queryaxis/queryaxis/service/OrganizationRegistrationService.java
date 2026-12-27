package com.queryaxis.queryaxis.service;

import com.queryaxis.queryaxis.dto.RegisterOrganizationRequest;
import com.queryaxis.queryaxis.dto.RegisterOrganizationResponse;
import com.queryaxis.queryaxis.model.Role;
import com.queryaxis.queryaxis.model.Tenant;
import com.queryaxis.queryaxis.model.User;
import com.queryaxis.queryaxis.model.UserStatus;
import com.queryaxis.queryaxis.repository.TenantRepository;
import com.queryaxis.queryaxis.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrganizationRegistrationService {

    static final int MAX_CODE_GENERATION_ATTEMPTS = 5;

    private final TenantRepository tenantRepository;
    private final UserRepository userRepository;
    private final OrganizationCodeGenerator organizationCodeGenerator;
    private final PasswordEncoder passwordEncoder;
    private final TransactionTemplate transactionTemplate;

    public RegisterOrganizationResponse register(RegisterOrganizationRequest request) {
        String organizationName = request.organizationName().strip();
        String adminFullName = request.adminFullName().strip();
        String normalizedEmail = EmailNormalizer.normalize(request.adminEmail());
        String passwordHash = passwordEncoder.encode(request.password());

        for (int attempt = 1; attempt <= MAX_CODE_GENERATION_ATTEMPTS; attempt++) {
            String candidateCode = organizationCodeGenerator.generate(organizationName);
            if (tenantRepository.existsByOrganizationCode(candidateCode)) {
                log.warn("Organization code collision detected before insert on attempt {}/{}",
                        attempt, MAX_CODE_GENERATION_ATTEMPTS);
                continue;
            }

            try {
                RegisterOrganizationResponse response = transactionTemplate.execute(status ->
                        createTenantAndOwner(
                                organizationName,
                                candidateCode,
                                adminFullName,
                                normalizedEmail,
                                passwordHash
                        )
                );
                if (response != null) {
                    return response;
                }
            } catch (DataIntegrityViolationException ex) {
                log.warn("Organization code constraint collision on attempt {}/{}",
                        attempt, MAX_CODE_GENERATION_ATTEMPTS, ex);
            }
        }

        throw new IllegalStateException(
                "Unable to generate a unique organization code after "
                        + MAX_CODE_GENERATION_ATTEMPTS + " attempts"
        );
    }

    private RegisterOrganizationResponse createTenantAndOwner(
            String organizationName,
            String organizationCode,
            String adminFullName,
            String normalizedEmail,
            String passwordHash
    ) {
        Tenant tenant = new Tenant();
        tenant.setName(organizationName);
        tenant.setOrganizationCode(organizationCode);
        tenant.setActive(true);
        tenant = tenantRepository.saveAndFlush(tenant);

        User owner = new User();
        owner.setTenant(tenant);
        owner.setFullName(adminFullName);
        owner.setEmail(normalizedEmail);
        owner.setPasswordHash(passwordHash);
        owner.setRole(Role.ADMIN);
        owner.setStatus(UserStatus.ACTIVE);
        owner.setEmailVerified(false);
        owner.setMustChangePassword(false);
        owner = userRepository.saveAndFlush(owner);

        tenant.setOwnerUserId(owner.getId());
        tenant = tenantRepository.saveAndFlush(tenant);

        log.info("Registered tenant {} with organizationCode={} and ownerUserId={}",
                tenant.getId(), tenant.getOrganizationCode(), owner.getId());

        return RegisterOrganizationResponse.from(tenant, owner);
    }
}