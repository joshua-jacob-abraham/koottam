package com.abraham.server.skill.dto;

import java.util.UUID;

public record SkillResponse(
    UUID id,
    String name
) {}