package com.shinobiverse.reward_service.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
        name = "rewards",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_reward_mission",
                        columnNames = "mission_id"
                )
        },
        indexes = {
                @Index(
                        name = "idx_reward_shinobi",
                        columnList = "shinobi_id"
                )
        }
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Reward {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "event_id", nullable = false, unique = true)
    private UUID eventId;

    @Column(name = "mission_id", nullable = false)
    private UUID missionId;

    @Column(name = "shinobi_id", nullable = false)
    private UUID shinobiId;

    @Column(name = "reward_amount", nullable = false, precision = 19, scale = 2)
    private BigDecimal rewardAmount;

    @Column(name = "earned_at", nullable = false)
    private Instant earnedAt;
}