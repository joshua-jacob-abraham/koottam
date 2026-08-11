package com.abraham.server.team.entity;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.hibernate.annotations.CreationTimestamp;

import com.abraham.server.event.entity.Event;
import com.abraham.server.skill.entity.Skill;
import com.abraham.server.team.enums.TeamStatus;
import com.abraham.server.team.enums.TeamVisibility;
import com.abraham.server.user.entity.User;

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
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
@Table(name = "teams")
public class Team {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @NotBlank
    @Size(max = 100)
    @Column(nullable = false)
    private String name;

    @Size(max = 2000)
    @Column(columnDefinition = "TEXT")
    private String description;

    @Min(2)
    @Max(50)
    @Column(nullable = false)
    private Integer capacity;

    private boolean acceptingRequests = true;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TeamStatus status = TeamStatus.OPEN;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "leader_id", nullable = false)
    private User leader;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "event_id", nullable = false)
    private Event event;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TeamVisibility visibility = TeamVisibility.PUBLIC;

    @OneToMany(
        mappedBy = "team",
        cascade = CascadeType.ALL,
        orphanRemoval = true
    )
    private Set<TeamMember> members = new HashSet<>();

    @OneToMany(
        mappedBy = "team",
        cascade = CascadeType.ALL,
        orphanRemoval = true
    )
    private Set<TeamRequiredSkill> requiredSkills = new HashSet<>();   

    @OneToOne(
        mappedBy = "team",
        cascade = CascadeType.ALL,
        orphanRemoval = true
    )
    private TeamJoinPolicy joinPolicy;

    public void addMember(TeamMember member) {
        this.members.add(member);
        member.setTeam(this);
    }

    public void addRequiredSkill(Skill skill) {
        TeamRequiredSkill trs = new TeamRequiredSkill();
        trs.setSkill(skill);
        trs.setTeam(this);
        
        this.requiredSkills.add(trs);
    }
    
    public void setJoinPolicy(TeamJoinPolicy policy) {
        this.joinPolicy = policy;
        if (policy != null) {
            policy.setTeam(this);
        }
    }

    public void updateRequiredSkills(Set<Skill> targetSkills) {
        if (targetSkills == null) {
            this.requiredSkills.clear();
            return;
        }

        this.requiredSkills.removeIf(trs -> !targetSkills.contains(trs.getSkill()));

        Set<Skill> remainingSkills = this.requiredSkills.stream()
                .map(TeamRequiredSkill::getSkill)
                .collect(Collectors.toSet());

        for (Skill skill : targetSkills) {
            if (!remainingSkills.contains(skill)) {
                this.addRequiredSkill(skill);
            }
        }
    }
    
}