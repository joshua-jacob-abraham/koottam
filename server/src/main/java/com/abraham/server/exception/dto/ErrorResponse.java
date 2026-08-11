package com.abraham.server.exception.dto;

import java.time.Instant;

public record ErrorResponse(
    Instant timestamp,
    int statusCode,
    String error,
    String message,
    String path
) {}
