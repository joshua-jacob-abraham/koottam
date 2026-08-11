package com.abraham.server.team.mapper;

import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import com.abraham.server.organization.mapper.OrganizationMapper;
import com.abraham.server.team.dto.JoinPolicyResponse;
import com.abraham.server.team.entity.TeamJoinPolicy;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class JoinPolicyMapper {
    private OrganizationMapper organizationMapper;

    public JoinPolicyResponse toJoinPolicyResponse(TeamJoinPolicy teamJoinPolicy){
        return new JoinPolicyResponse(
            teamJoinPolicy.getOrganizationMode(),
            teamJoinPolicy.getOrganizations().stream()
                .map(allowedOrg -> allowedOrg.getOrganization())
                .map(organizationMapper::toOrganizationResponse)
                .collect(Collectors.toSet()),
            teamJoinPolicy.getLocationMode(),
            teamJoinPolicy.getLocations().stream()
                .map(allowedLoc -> allowedLoc.getLocation())
                .collect(Collectors.toSet()),
            teamJoinPolicy.getGenderMode(),
            teamJoinPolicy.getGender()
        );
    }
}
