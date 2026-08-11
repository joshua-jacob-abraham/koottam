package com.abraham.server.team.dto;

import java.util.List;
import java.util.UUID;

import com.abraham.server.event.dto.EventSummaryResponse;
import com.abraham.server.skill.dto.SkillResponse;
import com.abraham.server.team.enums.TeamStatus;
import com.abraham.server.user.dto.UserSummaryResponse;

public record TeamResponse(

    UUID id,

    String name,

    String description,

    EventSummaryResponse event,

    UserSummaryResponse leader,

    int memberCount,

    int capacity,

    TeamStatus status,

    boolean acceptingRequests,

    List<UserSummaryResponse> members,

    List<SkillResponse> requiredSkills,

    JoinPolicyResponse joinPolicy
) {}