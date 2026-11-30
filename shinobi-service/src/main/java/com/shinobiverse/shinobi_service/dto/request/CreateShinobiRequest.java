package com.shinobiverse.shinobi_service.dto.request;

import com.shinobiverse.shinobi_service.enums.ChakraNature;
import com.shinobiverse.shinobi_service.enums.NinjaRank;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateShinobiRequest(

        @NotBlank(message = "Shinobi name is required")
        @Size(max = 100)
        String name,

        @NotBlank(message = "Village is required")
        @Size(max = 100)
        String village,

        @NotNull(message = "Rank is required")
        NinjaRank rank,

        @NotNull(message = "Chakra nature is required")
        ChakraNature chakraNature,

        @Size(max = 100)
        String team
) {
}
