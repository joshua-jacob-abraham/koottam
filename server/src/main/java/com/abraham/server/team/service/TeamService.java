package com.abraham.server.team.service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.abraham.server.common.security.CurrentUserService;
import com.abraham.server.event.entity.Event;
import com.abraham.server.event.repository.EventRepository;
import com.abraham.server.exception.ResourceNotFoundException;
import com.abraham.server.exception.UnauthorizedException;
import com.abraham.server.organization.entity.Organization;
import com.abraham.server.organization.service.OrganizationService;
import com.abraham.server.skill.entity.Skill;
import com.abraham.server.skill.service.SkillService;
import com.abraham.server.team.dto.CreateTeamRequest;
import com.abraham.server.team.dto.JoinPolicyRequest;
import com.abraham.server.team.dto.TeamResponse;
import com.abraham.server.team.dto.TeamSummaryResponse;
import com.abraham.server.team.dto.UpdateTeamRequest;
import com.abraham.server.team.entity.Team;
import com.abraham.server.team.entity.TeamJoinPolicy;
import com.abraham.server.team.entity.TeamMember;
import com.abraham.server.team.enums.JoinConstraintMode;
import com.abraham.server.team.enums.TeamMemberRole;
import com.abraham.server.team.enums.TeamStatus;
import com.abraham.server.team.mapper.TeamMapper;
import com.abraham.server.team.repository.TeamRepository;
import com.abraham.server.user.entity.User;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TeamService {
    private final TeamMapper teamMapper;
    private final SkillService skillService;
    private final CurrentUserService currentUserService;
    private final OrganizationService organizationService;
    
    private final TeamRepository teamRepository;
    private final EventRepository eventRepository;

    private void validateJoinPolicy(JoinPolicyRequest jp) {
        if (jp == null) {
            return; 
        }

        if (jp.organizationMode() != JoinConstraintMode.ANY &&
            (jp.organizations() == null || jp.organizations().isEmpty())) {
            throw new IllegalArgumentException(
                "Organizations must be provided when organizationMode is not ANY."
            );
        }

        if (jp.locationMode() != JoinConstraintMode.ANY &&
            (jp.locations() == null || jp.locations().isEmpty())) {
            throw new IllegalArgumentException(
                "Locations must be provided when locationMode is not ANY."
            );
        }

        if (jp.genderMode() != JoinConstraintMode.ANY && jp.gender() == null) {
            throw new IllegalArgumentException("Gender must be specified when genderMode is not ANY");
        }
    }

    private void mergeJoinPolicy(JoinPolicyRequest jp, Set<Organization> organizations, TeamJoinPolicy policy) {
        policy.setOrganizationMode(jp.organizationMode());
        policy.setLocationMode(jp.locationMode());
        policy.setGenderMode(jp.genderMode());
        policy.setGender(jp.gender());

        policy.updateAllowedOrganizations(organizations);

        policy.updateAllowedLocations(jp.locations()); 
    }

    @Transactional
    public TeamResponse createTeam(CreateTeamRequest request){
        User leader = currentUserService.getCurrentUser();
        if (leader == null) {
            throw new UnauthorizedException("User must be logged in.");
        }

        validateJoinPolicy(request.joinPolicy());
        
        Event event = eventRepository.findById(request.eventId())
            .orElseThrow(() -> new ResourceNotFoundException("Event does not exist"));

        Set<Skill> requiredSkills = skillService.resolveSkills(request.requiredSkills());
        Set<Organization> organizations = new HashSet<>();

        if (request.joinPolicy() != null &&
            request.joinPolicy().organizations() != null) {

            organizations = organizationService.resolveOrganizations(
                request.joinPolicy().organizations()
            );
        }
        
        Team team = teamMapper.toTeam(request, leader, event);

        TeamMember leaderMember = new TeamMember();

        leaderMember.setUser(leader);
        leaderMember.setRole(TeamMemberRole.LEADER);

        team.addMember(leaderMember);

        for (Skill skill : requiredSkills) {
            team.addRequiredSkill(skill);
        }

        JoinPolicyRequest jp = request.joinPolicy();
        if(jp != null){
            TeamJoinPolicy policy = new TeamJoinPolicy();
            mergeJoinPolicy(jp, organizations, policy);
            team.setJoinPolicy(policy);
        }

        Team savedTeam = teamRepository.save(team);
        return teamMapper.toTeamResponse(savedTeam);        
    }

    public TeamResponse getTeam(UUID id){
        return teamMapper.toTeamResponse(
                    teamRepository.findById(id)
                        .orElseThrow(() -> new ResourceNotFoundException("Team does not exist")));
    }

    public List<TeamSummaryResponse> getTeamsByEventId(UUID eventId) {
        return teamRepository
            .findByEventIdAndStatusOrderByCreatedAtDesc(eventId, TeamStatus.OPEN).stream()
            .map(teamMapper::toTeamSummaryResponse)
            .toList();
    }

    public List<TeamSummaryResponse> getFeed() {
        return teamRepository.findByStatusOrderByCreatedAtDesc(TeamStatus.OPEN).stream()
            .map(teamMapper::toTeamSummaryResponse)
            .toList();
    }

    @Transactional
    public TeamResponse updateTeam(UpdateTeamRequest request, UUID id) {
        User currentUser = currentUserService.getCurrentUser();
        if (currentUser == null) {
            throw new UnauthorizedException("User must be logged in.");
        }

        Team team = teamRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Team does not exist"));
    
        if(!team.getLeader().equals(currentUser)) 
            throw new UnauthorizedException("Not authorized to perform update action.");

        validateJoinPolicy(request.joinPolicy());

        if (request.capacity() < team.getMembers().size()) {
            throw new IllegalArgumentException(
                "Capacity cannot be less than current member count."
            );
        }
    
        team.setName(request.name());
        team.setDescription(request.description());
        team.setCapacity(request.capacity());
        team.setAcceptingRequests(request.acceptingRequests());
    
        JoinPolicyRequest jp = request.joinPolicy();
        if (jp != null) {
            TeamJoinPolicy existingPolicy = team.getJoinPolicy();
            if (existingPolicy == null) {
                existingPolicy = new TeamJoinPolicy();
                team.setJoinPolicy(existingPolicy);
            }
            
            Set<Organization> organizations = jp.organizations() != null 
                ? organizationService.resolveOrganizations(jp.organizations()) 
                : new HashSet<>();

            mergeJoinPolicy(jp, organizations, existingPolicy); 
        } else {
            team.setJoinPolicy(null);
        }
        
        Set<Skill> targetSkills = request.requiredSkills() != null 
            ? skillService.resolveSkills(request.requiredSkills()) 
            : new HashSet<>();
    
        team.updateRequiredSkills(targetSkills);
        
        Team updatedTeam = teamRepository.save(team);
        return teamMapper.toTeamResponse(updatedTeam);
    }

    public void deleteTeam(UUID id) {
        User currentUser = currentUserService.getCurrentUser();
        if (currentUser == null) {
            throw new UnauthorizedException("User must be logged in.");
        }

        Team team = teamRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Team does not exist"));

        if(!team.getLeader().equals(currentUser)) 
            throw new UnauthorizedException("Not authorized to perform action delete");

        teamRepository.delete(team);
    }
}
