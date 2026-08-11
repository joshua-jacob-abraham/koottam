package com.abraham.server.skill.mapper;

import org.springframework.stereotype.Component;

import com.abraham.server.skill.dto.SkillResponse;
import com.abraham.server.skill.entity.Skill;

@Component
public class SkillMapper {
    public SkillResponse toSkillResponse(Skill skill) {
        return new SkillResponse(skill.getId(), skill.getName());
    }
}
