package com.shinobiverse.team_service.dto.request;

import com.shinobiverse.team_service.enums.TeamRank;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateTeamRequest(

        @NotBlank
        @Size(max = 50)
        String name,

        @NotBlank
        @Size(max = 50)
        String village,

        @Size(max = 500)
        String description,

        @NotNull
        TeamRank rank
) {
}