package com.shinobiverse.mission_service.dto.event;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record MissionCompletedEvent(
        UUID eventId,
        UUID missionId,
        UUID shinobiId,
        BigDecimal rewardAmount,
        Instant completedAt
) {
}