package com.shinobiverse.team_service.dto.response;


import com.shinobiverse.team_service.enums.TeamRank;
import com.shinobiverse.team_service.enums.TeamStatus;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record TeamResponse(
        UUID id,
        String name,
        String village,
        String description,
        TeamRank rank,
        TeamStatus status,
        UUID leaderShinobiId,
        List<TeamMemberResponse> members,
        Instant createdAt,
        Instant updatedAt
) {
}