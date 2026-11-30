package com.shinobiverse.mission_service.dto.request;


import com.shinobiverse.mission_service.enums.MissionRank;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.UUID;

public record CreateMissionRequest(

        @NotBlank(message = "Mission title is required")
        @Size(max = 150)
        String title,

        @Size(max = 1000)
        String description,

        @NotNull(message = "Mission rank is required")
        MissionRank rank,

        @NotNull(message = "Shinobi ID is required")
        UUID assignedShinobiId,

        @NotNull(message = "Reward is required")
        @DecimalMin(value = "0.0", message = "Reward cannot be negative")
        BigDecimal reward
) {
}
