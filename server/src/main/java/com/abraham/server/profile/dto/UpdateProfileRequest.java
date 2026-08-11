package com.abraham.server.profile.dto;

import java.util.Set;

import org.hibernate.validator.constraints.URL;

import jakarta.validation.constraints.Size;

public record UpdateProfileRequest(

    @Size(max = 100)
    String profession,

    @Size(max = 500)
    String bio,

    @Size(max = 100)
    String location,

    @URL
    String githubUrl,

    @URL
    String linkedinUrl,

    Set<String> skills,

    String primaryOrganization,
    Set<String> organizations
) {}