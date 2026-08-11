package com.abraham.server.auth.dto;

import java.util.UUID;

public record AuthResponse(
    UUID id,
    String token,
    String name,
    String email
) {}
