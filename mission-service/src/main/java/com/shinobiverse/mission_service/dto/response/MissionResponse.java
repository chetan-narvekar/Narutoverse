package com.shinobiverse.mission_service.dto.response;

import com.shinobiverse.mission_service.enums.MissionRank;
import com.shinobiverse.mission_service.enums.MissionStatus;

import java.math.BigDecimal;
import java.util.UUID;

public record MissionResponse(
        UUID id,
        String title,
        String description,
        MissionRank rank,
        MissionStatus status,
        UUID assignedShinobiId,
        BigDecimal reward
) {
}
