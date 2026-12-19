package com.shinobiverse.reward_service.repository;

import com.shinobiverse.reward_service.entity.Reward;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public interface RewardRepository extends JpaRepository<Reward, UUID> {

    Page<Reward> findByShinobiId(UUID shinobiId, Pageable pageable);

    @Query("""
            SELECT COALESCE(SUM(r.rewardAmount), 0)
            FROM Reward r
            WHERE r.shinobiId = :shinobiId
            """)
    BigDecimal calculateTotalRewardsByShinobiId(
            @Param("shinobiId") UUID shinobiId
    );

    @Modifying
    @Query(value = """
            INSERT INTO rewards (
                id,
                event_id,
                mission_id,
                shinobi_id,
                reward_amount,
                earned_at
            )
            VALUES (
                :id,
                :eventId,
                :missionId,
                :shinobiId,
                :rewardAmount,
                :earnedAt
            )
            ON CONFLICT DO NOTHING
            """, nativeQuery = true)
    int insertRewardIfAbsent(
            @Param("id") UUID id,
            @Param("eventId") UUID eventId,
            @Param("missionId") UUID missionId,
            @Param("shinobiId") UUID shinobiId,
            @Param("rewardAmount") BigDecimal rewardAmount,
            @Param("earnedAt") Instant earnedAt
    );
}
