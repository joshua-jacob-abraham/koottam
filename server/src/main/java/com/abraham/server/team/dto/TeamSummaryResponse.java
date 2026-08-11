package com.abraham.server.team.dto;

import java.util.List;
import java.util.UUID;

import com.abraham.server.team.enums.TeamStatus;

public record TeamSummaryResponse(

    UUID id,

    String name,

    String eventName,

    UUID eventId,

    int memberCount,

    int capacity,

    TeamStatus status,

    List<String> requiredSkills
) {}