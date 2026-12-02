package com.shinobiverse.auth_service.dto.response;

import java.util.List;

public record TokenResponse(

        String accessToken,

        String tokenType,

        long expiresIn,

        List<String> scopes,

        String refreshToken,

        long refreshTokenExpiresIn

) {}