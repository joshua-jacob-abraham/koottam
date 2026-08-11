package com.abraham.server.profile.service;

import com.abraham.server.organization.entity.Organization;
import com.abraham.server.organization.repository.OrganizationRepository;

import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.abraham.server.common.security.CurrentUserService;
import com.abraham.server.organization.service.OrganizationService;
import com.abraham.server.profile.dto.MyProfileResponse;
import com.abraham.server.profile.dto.PublicProfileResponse;
import com.abraham.server.profile.dto.UpdateProfileRequest;
import com.abraham.server.profile.mapper.ProfileMapper;
import com.abraham.server.skill.service.SkillService;
import com.abraham.server.user.entity.User;
import com.abraham.server.user.repository.UserRepository;
import com.abraham.server.userorganization.entity.UserOrganization;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProfileService {
    private final OrganizationRepository organizationRepository;
    private final CurrentUserService currentUserService;
    private final OrganizationService organizationService;
    private final ProfileMapper profileMapper;
    private final UserRepository userRepository;
    private final SkillService skillService;

    public MyProfileResponse getMyProfile(){
        User currentUser = currentUserService.getCurrentUser();
        return profileMapper.toMyProfileResponse(currentUser);
    }

    public PublicProfileResponse getPublicProfile(UUID id){
        User user = userRepository.findById(id)
            .orElseThrow(() -> new UsernameNotFoundException("User not found."));
       
        return profileMapper.toPublicProfileResponse(user);
    }

    public MyProfileResponse updateProfile(UpdateProfileRequest request){
        User currentUser = currentUserService.getCurrentUser();

        if(request.bio() != null) 
            currentUser.setBio(request.bio());

        if(request.location() != null) 
            currentUser.setLocation(request.location());
        
        if(request.githubUrl() != null) 
            currentUser.setGithubUrl(request.githubUrl());
        
        if(request.profession() != null) 
            currentUser.setProfession(request.profession());
        
        if(request.linkedinUrl() != null) 
            currentUser.setLinkedinUrl(request.linkedinUrl());

        if(request.skills() != null) {
            currentUser.setSkills(
                skillService.resolveSkills(request.skills())
            );
        }

        if(request.organizations() != null && request.primaryOrganization() != null) {
            String primary = request.primaryOrganization().trim();
            boolean exists = request.organizations().stream()
                .anyMatch(org -> org.equalsIgnoreCase(primary));

            if (!exists){
                throw new IllegalArgumentException(
                    "Primary organization must be one of the selected organizations."
                );
            }

            Set<UserOrganization> userOrgs = organizationService.resolveOrganizations(request.organizations()).stream()
                .map(org -> {
                    UserOrganization userOrg = new UserOrganization();
                    userOrg.setOrganization(org);
                    userOrg.setUser(currentUser);
                    return userOrg;
                })
                .collect(Collectors.toSet());
            
            Organization primaryOrganization = organizationRepository
                .findByNameIgnoreCase(primary)
                .orElseThrow(() -> new IllegalArgumentException("Primary organization not found"));
         
            for (UserOrganization userOrg : userOrgs) {
                if (userOrg.getOrganization().getId().equals(primaryOrganization.getId())) {
                    userOrg.setPrimaryOrganization(true);
                } else {
                    userOrg.setPrimaryOrganization(false);
                }
            }

            currentUser.getOrganizations().clear();
            currentUser.getOrganizations().addAll(userOrgs);
        }

        User saved = userRepository.save(currentUser);
        
        return profileMapper.toMyProfileResponse(saved);
    }
}
