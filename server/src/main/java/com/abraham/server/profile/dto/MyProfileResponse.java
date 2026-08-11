package com.abraham.server.profile.dto;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import com.abraham.server.organization.dto.UserOrganizationResponse;
import com.abraham.server.skill.dto.SkillResponse;

public record MyProfileResponse(
    UUID id,
    String name,
    String email,
    String profession,
    String bio,
    String location,
    String githubUrl,
    String linkedinUrl,
    List<SkillResponse> skills,
    Set<UserOrganizationResponse> organizations
) {};
