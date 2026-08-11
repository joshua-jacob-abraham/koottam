package com.abraham.server.team.dto;

import java.util.Set;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateTeamRequest(

    @NotBlank
    @Size(max = 100)
    String name,

    @Size(max = 2000)
    String description,

    @Min(2)
    @Max(50)
    Integer capacity,

    Set<String> requiredSkills,

    JoinPolicyRequest joinPolicy,
    
    boolean acceptingRequests
) {}