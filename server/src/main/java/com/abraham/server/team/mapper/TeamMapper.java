package com.abraham.server.team.mapper;

import org.springframework.stereotype.Component;

import com.abraham.server.event.entity.Event;
import com.abraham.server.event.mapper.EventMapper;
import com.abraham.server.skill.entity.Skill;
import com.abraham.server.skill.mapper.SkillMapper;
import com.abraham.server.team.dto.CreateTeamRequest;
import com.abraham.server.team.dto.TeamResponse;
import com.abraham.server.team.dto.TeamSummaryResponse;
import com.abraham.server.team.entity.Team;
import com.abraham.server.team.entity.TeamMember;
import com.abraham.server.team.entity.TeamRequiredSkill;
import com.abraham.server.team.enums.TeamStatus;
import com.abraham.server.user.entity.User;
import com.abraham.server.user.mapper.UserMapper;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class TeamMapper {
    private final UserMapper userMapper;
    private final EventMapper eventMapper;
    private final SkillMapper skillMapper;
    private final JoinPolicyMapper joinPolicyMapper;

    public TeamResponse toTeamResponse(Team team){
        return new TeamResponse(
            team.getId(),
            team.getName(),
            team.getDescription(),
            eventMapper.toEventSummaryResponse(team.getEvent()),
            userMapper.toUserSummaryResponse(team.getLeader()),
            team.getMembers().size(),
            team.getCapacity(),
            team.getStatus(),
            team.isAcceptingRequests(),
            team.getMembers().stream()
                .map(TeamMember::getUser)
                .map(userMapper::toUserSummaryResponse)
                .toList(),
            team.getRequiredSkills().stream()
                .map(TeamRequiredSkill::getSkill)
                .map(skillMapper::toSkillResponse)
                .toList(),
            joinPolicyMapper.toJoinPolicyResponse(team.getJoinPolicy())
        );
    }

    public TeamSummaryResponse toTeamSummaryResponse(Team team){
        return new TeamSummaryResponse(
            team.getId(),
            team.getName(),
            team.getEvent().getTitle(),
            team.getEvent().getId(),
            team.getMembers().size(),
            team.getCapacity(),
            team.getStatus(),
            team.getRequiredSkills().stream()
                .map(TeamRequiredSkill::getSkill)
                .map(Skill::getName)
                .toList()
        );
    }

    public Team toTeam(CreateTeamRequest request, User leader, Event event){
        Team team = new Team();
        team.setName(request.name());
        team.setDescription(request.description());
        team.setCapacity(request.capacity());

        team.setLeader(leader);
        team.setEvent(event);

        team.setStatus(TeamStatus.OPEN);
        team.setAcceptingRequests(true);
        return team;
    }
}
