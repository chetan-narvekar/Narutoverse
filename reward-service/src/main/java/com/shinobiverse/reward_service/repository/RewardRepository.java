package com.shinobiverse.reward_service.repository;

import com.shinobiverse.reward_service.entity.Reward;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public interface RewardRepository extends JpaRepository<Reward, UUID> {

    boolean existsByEventId(UUID eventId);

    boolean existsByMissionId(UUID missionId);

    Page<Reward> findByShinobiId(UUID shinobiId, Pageable pageable);

    @Query("""
            SELECT COALESCE(SUM(r.rewardAmount), 0)
            FROM Reward r
            WHERE r.shinobiId = :shinobiId
            """)
    BigDecimal calculateTotalRewardsByShinobiId(
            @Param("shinobiId") UUID shinobiId
    );
}