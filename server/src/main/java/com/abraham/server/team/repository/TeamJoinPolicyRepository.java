package com.abraham.server.team.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.abraham.server.team.entity.Team;
import com.abraham.server.team.entity.TeamJoinPolicy;

public interface TeamJoinPolicyRepository extends JpaRepository<TeamJoinPolicy, UUID> {
    Optional<TeamJoinPolicy> findByTeam(Team team);
}
