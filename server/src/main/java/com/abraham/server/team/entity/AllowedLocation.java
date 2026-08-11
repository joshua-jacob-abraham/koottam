package com.abraham.server.team.entity;

import java.util.UUID;

import jakarta.persistence.Column;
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
    name = "team_allowed_locations",
    uniqueConstraints = {
        @UniqueConstraint(
            columnNames = {
                "join_policy_id",
                "location"
            }
        )
    }
)
public class AllowedLocation {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "join_policy_id", nullable = false)
    private TeamJoinPolicy joinPolicy;

    @Column(nullable = false)
    private String location;
}