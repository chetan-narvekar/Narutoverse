package com.shinobiverse.reward_service.repository;

import com.shinobiverse.reward_service.entity.Reward;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface RewardRepository extends JpaRepository<Reward, UUID> {

    boolean existsByEventId(UUID eventId);

    boolean existsByMissionId(UUID missionId);

    List<Reward> findByShinobiId(UUID shinobiId);
}