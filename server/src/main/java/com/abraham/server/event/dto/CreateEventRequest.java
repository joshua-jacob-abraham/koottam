package com.abraham.server.event.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.abraham.server.event.enums.EventMode;

public record CreateEventRequest(
    String title,
    String description,
    String location,
    EventMode mode,
    BigDecimal fee,
    LocalDate startDate,
    LocalDate endDate
) {}
