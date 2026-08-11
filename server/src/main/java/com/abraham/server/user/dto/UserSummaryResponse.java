package com.abraham.server.user.dto;

import java.util.UUID;

public record UserSummaryResponse(

    UUID id,

    String name,

    String profession,

    String location
) {}
