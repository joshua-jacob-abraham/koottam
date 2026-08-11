package com.abraham.server.security.dto;

import java.util.UUID;

import com.abraham.server.user.entity.Role;

public record SecurityUserDto(
    UUID id,
    String email,
    String password,
    Role role
) {}
