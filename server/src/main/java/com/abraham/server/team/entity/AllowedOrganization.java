package com.abraham.server.team.entity;

import java.util.UUID;

import com.abraham.server.organization.entity.Organization;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
@Table(
    name = "team_allowed_organizations",
    uniqueConstraints = {
        @UniqueConstraint(
            columnNames = {
                "join_policy_id",
                "organization_id"
            }
        )
    }
)
public class AllowedOrganization {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "join_policy_id", nullable = false)
    private TeamJoinPolicy joinPolicy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;
}