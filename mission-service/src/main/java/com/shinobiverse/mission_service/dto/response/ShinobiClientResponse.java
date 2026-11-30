package com.shinobiverse.mission_service.dto.response;


import java.util.UUID;

public record ShinobiClientResponse(
        UUID id,
        String name,
        String village,
        String rank,
        String chakraNature,
        String team
) {
}
