package com.shinobiverse.reward_service.dto.respone;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record RewardResponse(
        UUID id,
        UUID eventId,
        UUID missionId,
        UUID shinobiId,
        BigDecimal rewardAmount,
        Instant earnedAt
) {}
