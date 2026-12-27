package com.queryaxis.queryaxis.dto;

import com.queryaxis.queryaxis.model.Role;
import com.queryaxis.queryaxis.model.Tenant;
import com.queryaxis.queryaxis.model.User;
import com.queryaxis.queryaxis.model.UserStatus;

import java.time.Instant;
import java.util.UUID;

public record RegisterOrganizationResponse(
        UUID tenantId,
        String organizationName,
        String organizationCode,
        UUID ownerUserId,
        String ownerFullName,
        String ownerEmail,
        Role role,
        UserStatus status,
        Instant createdAt
) {
    public static RegisterOrganizationResponse from(Tenant tenant, User owner) {
        return new RegisterOrganizationResponse(
                tenant.getId(),
                tenant.getName(),
                tenant.getOrganizationCode(),
                owner.getId(),
                owner.getFullName(),
                owner.getEmail(),
                owner.getRole(),
                owner.getStatus(),
                tenant.getCreatedAt()
        );
    }
}