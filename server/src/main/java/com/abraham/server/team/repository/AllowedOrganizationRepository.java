package com.abraham.server.team.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.abraham.server.team.entity.AllowedOrganization;
import com.abraham.server.team.entity.TeamJoinPolicy;

public interface AllowedOrganizationRepository extends JpaRepository<AllowedOrganization, UUID>{
    List<AllowedOrganization> findAllByJoinPolicy(TeamJoinPolicy policy);
}
