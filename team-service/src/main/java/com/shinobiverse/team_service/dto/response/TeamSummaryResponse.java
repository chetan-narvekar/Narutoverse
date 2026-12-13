package com.shinobiverse.team_service.dto.response;

import com.shinobiverse.team_service.enums.TeamRank;
import com.shinobiverse.team_service.enums.TeamStatus;

import java.util.UUID;

public record TeamSummaryResponse(
        UUID id,
        String name,
        String village,
        TeamRank rank,
        TeamStatus status,
        UUID leaderShinobiId,
        int memberCount
) {
}