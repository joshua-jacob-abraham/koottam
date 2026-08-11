package com.abraham.server.profile.mapper;

import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import com.abraham.server.organization.dto.UserOrganizationResponse;
import com.abraham.server.profile.dto.MyProfileResponse;
import com.abraham.server.profile.dto.PublicProfileResponse;
import com.abraham.server.skill.mapper.SkillMapper;
import com.abraham.server.user.entity.User;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class ProfileMapper {
    private final SkillMapper skillMapper;
    
    public MyProfileResponse toMyProfileResponse(User user) {
        return new MyProfileResponse(
            user.getId(),
            user.getName(),
            user.getEmail(),
            user.getProfession(),
            user.getBio(),
            user.getLocation(),
            user.getGithubUrl(),
            user.getLinkedinUrl(),
            user.getSkills().stream()
                .map(skillMapper::toSkillResponse)
                .toList(),
            user.getOrganizations().stream()
                .map(userOrg -> new UserOrganizationResponse(
                    userOrg.getOrganization().getId(),
                    userOrg.getOrganization().getName(),
                    userOrg.getOrganization().getType(),
                    userOrg.isPrimaryOrganization()
                ))
                .collect(Collectors.toSet())
        );
    }

    public PublicProfileResponse toPublicProfileResponse(User user) {
        return new PublicProfileResponse(
            user.getId(),
            user.getName(),
            user.getProfession(),
            user.getBio(),
            user.getLocation(),
            user.getGithubUrl(),
            user.getLinkedinUrl(),
            user.getSkills().stream()
                .map(skillMapper::toSkillResponse)
                .toList(),
             user.getOrganizations().stream()
                .map(userOrg -> new UserOrganizationResponse(
                    userOrg.getOrganization().getId(),
                    userOrg.getOrganization().getName(),
                    userOrg.getOrganization().getType(),
                    userOrg.isPrimaryOrganization()
                ))
                .collect(Collectors.toSet())
        );
    }
}
