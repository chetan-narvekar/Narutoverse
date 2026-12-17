package com.shinobiverse.reward_service.service.impl;

import com.shinobiverse.reward_service.dto.respone.RewardBalanceResponse;
import com.shinobiverse.reward_service.dto.respone.RewardHistoryResponse;
import com.shinobiverse.reward_service.dto.respone.RewardResponse;
import com.shinobiverse.reward_service.entity.Reward;
import com.shinobiverse.reward_service.event.MissionCompletedEvent;
import com.shinobiverse.reward_service.repository.RewardRepository;
import com.shinobiverse.reward_service.service.RewardService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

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

    @Override
    public RewardHistoryResponse getRewardsByShinobi(
            UUID shinobiId,
            int page,
            int size
    ) {
        PageRequest pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.DESC, "earnedAt")
        );

        Page<RewardResponse> rewards = rewardRepository
                .findByShinobiId(shinobiId, pageable)
                .map(this::mapToResponse);

        return new RewardHistoryResponse(rewards);
    }

    @Override
    public RewardResponse getRewardById(UUID rewardId) {
        Reward reward = rewardRepository.findById(rewardId)
                .orElseThrow(() -> new RuntimeException(
                        "Reward not found with ID: " + rewardId
                ));

        return mapToResponse(reward);
    }

    @Override
    public RewardBalanceResponse getRewardBalance(UUID shinobiId) {
        BigDecimal totalRewards =
                rewardRepository.calculateTotalRewardsByShinobiId(shinobiId);

        return new RewardBalanceResponse(
                shinobiId,
                totalRewards
        );
    }

    private RewardResponse mapToResponse(Reward reward) {
        return new RewardResponse(
                reward.getId(),
                reward.getEventId(),
                reward.getMissionId(),
                reward.getShinobiId(),
                reward.getRewardAmount(),
                reward.getEarnedAt()
        );
    }
}