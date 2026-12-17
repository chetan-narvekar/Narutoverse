package com.shinobiverse.reward_service.dto.respone;

import org.springframework.data.domain.Page;

public record RewardHistoryResponse(
        Page<RewardResponse> rewards
) {}
