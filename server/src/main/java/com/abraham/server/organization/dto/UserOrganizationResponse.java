package com.abraham.server.organization.dto;

import java.util.UUID;

import com.abraham.server.organization.enums.OrganizationType;

public record UserOrganizationResponse(
    UUID id,
    String name,
    OrganizationType type,
    boolean primary
) {}    

