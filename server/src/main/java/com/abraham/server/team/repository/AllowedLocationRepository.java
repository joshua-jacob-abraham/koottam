package com.abraham.server.team.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.abraham.server.team.entity.AllowedLocation;
import com.abraham.server.team.entity.TeamJoinPolicy;

public interface AllowedLocationRepository extends JpaRepository<AllowedLocation, UUID> {
    List<AllowedLocation> findAllByJoinPolicy(TeamJoinPolicy policy);
}
