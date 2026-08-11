package com.abraham.server.team.entity;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import com.abraham.server.organization.entity.Organization;
import com.abraham.server.team.enums.Gender;
import com.abraham.server.team.enums.JoinConstraintMode;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
@Table(name = "team_join_policies")
public class TeamJoinPolicy {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "team_id", nullable = false, unique = true)
    private Team team;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private JoinConstraintMode organizationMode = JoinConstraintMode.ANY;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private JoinConstraintMode locationMode = JoinConstraintMode.ANY;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private JoinConstraintMode genderMode = JoinConstraintMode.ANY;

    @Enumerated(EnumType.STRING)
    private Gender gender;

    @OneToMany(
        mappedBy = "joinPolicy",
        cascade = CascadeType.ALL,
        orphanRemoval = true
    )
    private Set<AllowedOrganization> organizations = new HashSet<>();

    @OneToMany(
        mappedBy = "joinPolicy",
        cascade = CascadeType.ALL,
        orphanRemoval = true
    )
    private Set<AllowedLocation> locations = new HashSet<>();

    public void addAllowedOrganization(Organization org) {
        AllowedOrganization ao = new AllowedOrganization();
        ao.setOrganization(org);
        ao.setJoinPolicy(this);
        this.organizations.add(ao);
    }

    public void addAllowedLocation(String location) {
        AllowedLocation al = new AllowedLocation();
        al.setLocation(location.toLowerCase());
        al.setJoinPolicy(this);
        this.locations.add(al);
    }

    public void updateAllowedOrganizations(Set<Organization> targetOrgs) {
        if (targetOrgs == null) {
            this.organizations.clear();
            return;
        }

        this.organizations.removeIf(ao -> !targetOrgs.contains(ao.getOrganization()));

        Set<Organization> remainingOrgs = this.organizations.stream()
                .map(AllowedOrganization::getOrganization)
                .collect(Collectors.toSet());

        for (Organization org : targetOrgs) {
            if (!remainingOrgs.contains(org)) {
                this.addAllowedOrganization(org);
            }
        }
    }

    public void updateAllowedLocations(Set<String> targetLocations) {
        if (targetLocations == null || targetLocations.isEmpty()) {
            this.locations.clear(); 
            return;
        }

        Set<String> cleanedTargets = targetLocations.stream()
                .filter(loc -> loc != null && !loc.isBlank())
                .map(String::trim)
                .collect(Collectors.toSet());

        this.locations.removeIf(al -> !cleanedTargets.contains(al.getLocation()));

        Set<String> remainingLocations = this.locations.stream()
                .map(AllowedLocation::getLocation)
                .collect(Collectors.toSet());

        for (String location : cleanedTargets) {
            if (!remainingLocations.contains(location)) {
                this.addAllowedLocation(location); 
            }
        }
    }
}