package com.abraham.server.organization.mapper;

import org.springframework.stereotype.Component;

import com.abraham.server.organization.dto.OrganizationResponse;
import com.abraham.server.organization.entity.Organization;

@Component
public class OrganizationMapper {
    public OrganizationResponse toOrganizationResponse(Organization organization) {
        return new OrganizationResponse(
            organization.getId(),
            organization.getName(),
            organization.getType()
        );
    }

    
}
