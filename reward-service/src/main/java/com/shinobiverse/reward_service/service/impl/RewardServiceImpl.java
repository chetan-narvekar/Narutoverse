package com.shinobiverse.reward_service.service.impl;

import com.shinobiverse.reward_service.entity.Reward;
import com.shinobiverse.reward_service.event.MissionCompletedEvent;
import com.shinobiverse.reward_service.repository.RewardRepository;
import com.shinobiverse.reward_service.service.RewardService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class RewardServiceImpl implements RewardService {

    private final RewardRepository rewardRepository;

    @Override
    @Transactional
    public void processMissionCompleted(MissionCompletedEvent event) {

        if (rewardRepository.existsByEventId(event.eventId())) {
            log.info("Duplicate event ignored: {}", event.eventId());
            return;
        }

        if (rewardRepository.existsByMissionId(event.missionId())) {
            log.info("Reward already exists for mission: {}", event.missionId());
            return;
        }

        Reward reward = Reward.builder()
                .eventId(event.eventId())
                .missionId(event.missionId())
                .shinobiId(event.shinobiId())
                .rewardAmount(event.rewardAmount())
                .earnedAt(event.completedAt())
                .build();

        rewardRepository.save(reward);

        log.info(
                "Reward saved successfully. Shinobi: {}, Amount: {}",
                event.shinobiId(),
                event.rewardAmount()
        );
    }
}