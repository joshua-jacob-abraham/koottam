package com.abraham.server.team.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.abraham.server.team.entity.Team;
import com.abraham.server.team.entity.TeamMember;
import com.abraham.server.user.entity.User;

public interface TeamMemberRepository extends JpaRepository<TeamMember, UUID> {

    List<TeamMember> findAllByTeam(Team team);

    boolean existsByTeamAndUser(
            Team team,
            User user
    );

    long countByTeam(Team team);

    Optional<TeamMember> findByTeamAndUser(
            Team team,
            User user
    );
}