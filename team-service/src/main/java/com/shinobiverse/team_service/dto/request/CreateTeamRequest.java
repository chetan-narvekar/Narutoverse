package com.shinobiverse.team_service.dto.request;

import com.shinobiverse.team_service.enums.TeamRank;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record CreateTeamRequest(

        @NotBlank(message = "Team name is required")
        @Size(max = 50, message = "Team name cannot exceed 50 characters")
        String name,

        @NotBlank(message = "Village is required")
        @Size(max = 50, message = "Village cannot exceed 50 characters")
        String village,

        @Size(max = 500, message = "Description cannot exceed 500 characters")
        String description,

        @NotNull(message = "Team rank is required")
        TeamRank rank,

        @NotNull(message = "Team leader ID is required")
        UUID leaderShinobiId
) {
}