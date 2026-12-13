package com.shinobiverse.team_service.dto.response;


import com.shinobiverse.team_service.enums.TeamRole;

import java.time.Instant;
import java.util.UUID;

public record TeamMemberResponse(
        UUID id,
        UUID shinobiId,
        TeamRole role,
        Instant joinedAt,
        Instant leftAt,
        boolean active
) {
}