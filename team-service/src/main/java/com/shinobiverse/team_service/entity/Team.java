package com.shinobiverse.team_service.entity;

import com.shinobiverse.team_service.enums.TeamRank;
import com.shinobiverse.team_service.enums.TeamStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(
        name = "teams",
        indexes = {
                @Index(name = "idx_team_village", columnList = "village"),
                @Index(name = "idx_team_status", columnList = "status")
        }
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Team {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true, length = 50)
    private String name;

    @Column(nullable = false, length = 50)
    private String village;

    @Column(length = 500)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TeamRank rank;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TeamStatus status;

    // UUID owned by Shinobi Service.
    // This is NOT a JPA relationship.
    @Column(name = "leader_shinobi_id", nullable = false)
    private UUID leaderShinobiId;

    @OneToMany(
            mappedBy = "team",
            cascade = CascadeType.ALL
    )
    @Builder.Default
    private List<TeamMember> members = new ArrayList<>();

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    @PrePersist
    protected void onCreate() {
        Instant now = Instant.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = Instant.now();
    }

    public void addMember(TeamMember member) {
        members.add(member);
        member.setTeam(this);
    }

    public void removeMember(TeamMember member) {
        member.leave();
    }
}