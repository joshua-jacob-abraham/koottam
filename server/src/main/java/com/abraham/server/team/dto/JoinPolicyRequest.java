package com.abraham.server.team.dto;

import java.util.Set;

import com.abraham.server.team.enums.Gender;
import com.abraham.server.team.enums.JoinConstraintMode;

public record JoinPolicyRequest(

    JoinConstraintMode organizationMode,

    Set<String> organizations,

    JoinConstraintMode locationMode,

    Set<String> locations,

    JoinConstraintMode genderMode,

    Gender gender
) {}
