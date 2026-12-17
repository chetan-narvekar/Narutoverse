package com.shinobiverse.reward_service.dto.respone;

import java.math.BigDecimal;
import java.util.UUID;

public record RewardBalanceResponse(
        UUID shinobiId,
        BigDecimal totalRewards
) {}
