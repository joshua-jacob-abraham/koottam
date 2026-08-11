package com.abraham.server.team.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.abraham.server.skill.entity.Skill;
import com.abraham.server.team.entity.Team;
import com.abraham.server.team.entity.TeamRequiredSkill;

public interface TeamRequiredSkillRepository extends JpaRepository<TeamRequiredSkill, UUID> {

    List<TeamRequiredSkill> findAllByTeam(Team team);

    boolean existsByTeamAndSkill(
            Team team,
            Skill skill
    );
}