package com.shinobiverse.reward_service.service;


import com.shinobiverse.reward_service.dto.respone.RewardBalanceResponse;
import com.shinobiverse.reward_service.dto.respone.RewardHistoryResponse;
import com.shinobiverse.reward_service.dto.respone.RewardResponse;
import com.shinobiverse.reward_service.event.MissionCompletedEvent;

import java.util.UUID;

public interface RewardService {

    void processMissionCompleted(MissionCompletedEvent event);

    RewardHistoryResponse getRewardsByShinobi(
            UUID shinobiId,
            int page,
            int size
    );

    RewardResponse getRewardById(UUID rewardId);

    RewardBalanceResponse getRewardBalance(UUID shinobiId);

}