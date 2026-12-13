package com.shinobiverse.team_service.dto.request;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record ChangeTeamLeaderRequest(
        @NotNull(message = "New leader ID is required")
        UUID newLeaderShinobiId
) {
}