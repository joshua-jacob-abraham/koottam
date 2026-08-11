package com.abraham.server.team.dto;

import java.util.Set;
import java.util.UUID;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateTeamRequest(

    @NotBlank
    @Size(max = 100)
    String name,

    @Size(max = 2000)
    String description,

    @NotNull
    UUID eventId,

    @NotNull
    @Min(2)
    @Max(50)
    Integer capacity,

    @NotEmpty
    Set<String> requiredSkills,

    JoinPolicyRequest joinPolicy
) {}