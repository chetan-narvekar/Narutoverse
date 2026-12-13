package com.shinobiverse.team_service.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ShinobiClientResponse(
        UUID id,
        String name,
        String village
) {
}