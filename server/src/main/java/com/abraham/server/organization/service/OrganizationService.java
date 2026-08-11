package com.abraham.server.organization.service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;

import com.abraham.server.organization.dto.OrganizationResponse;
import com.abraham.server.organization.entity.Organization;
import com.abraham.server.organization.mapper.OrganizationMapper;
import com.abraham.server.organization.repository.OrganizationRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OrganizationService {
    private final OrganizationRepository organizationRepository;
    private final OrganizationMapper organizationMapper;

    public List<OrganizationResponse> getAllOrganizations(){
        return organizationRepository.findAll().stream()
                .map(organizationMapper::toOrganizationResponse)
                .toList();
    }

    public Set<Organization> resolveOrganizations(Set<String> names){
        if (names == null || names.isEmpty()) {
            return new HashSet<>();
        }

        Set<Organization> organizations = new HashSet<>();

        for (String rawName : names) {
            if (rawName == null || rawName.isBlank()) {
                continue;
            }

            String name = rawName.trim();

            Organization organization = organizationRepository
                .findByNameIgnoreCase(name)
                .orElseGet(() -> {
                    Organization org = new Organization();
                    org.setName(name);
                    return organizationRepository.save(org);
                });

            organizations.add(organization);
        }

        return organizations;
    }
}
