package com.shinobiverse.auth_service.dto.response;

import java.util.UUID;

public record RegisterResponse(
        UUID id,
        String username,
        String email,
        String role,
        String message
) {}