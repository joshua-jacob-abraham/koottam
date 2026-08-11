package com.abraham.server.event.dto;

import java.time.LocalDate;
import java.util.UUID;

import com.abraham.server.event.enums.EventMode;

public record EventSummaryResponse(
    UUID id,
    String title,
    String location,
    EventMode mode,
    LocalDate startDate,
    LocalDate endDate
) {}
