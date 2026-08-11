package com.abraham.server.userorganization.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.abraham.server.userorganization.entity.UserOrganization;

public interface UserOrganizationRepository
        extends JpaRepository<UserOrganization, UUID> {
}