package com.abraham.server.skill.service;

import com.abraham.server.skill.dto.SkillResponse;
import com.abraham.server.skill.entity.Skill;
import com.abraham.server.skill.mapper.SkillMapper;
import com.abraham.server.skill.repository.SkillRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class SkillService {
    private final SkillRepository skillRepository;
    private final SkillMapper skillMapper; 

    public List<SkillResponse> getAllSkills(){
        return skillRepository.findAllByOrderByNameAsc().stream()
                .map(skillMapper::toSkillResponse) 
                .toList();
    }

    public Set<Skill> resolveSkills(Set<String> names){
        if (names == null || names.isEmpty()) {
            return new HashSet<>();
        }

        Set<Skill> skills = new HashSet<>();

        for (String rawName : names) {
            if (rawName == null || rawName.isBlank()) {
                continue;
            }

            String name = rawName.trim();

            Skill skill = skillRepository
                .findByNameIgnoreCase(name)
                .orElseGet(() -> {
                    Skill newSkill = new Skill();
                    newSkill.setName(name);
                    return skillRepository.save(newSkill);
                });

            skills.add(skill);
        }

        return skills;
    }
}
