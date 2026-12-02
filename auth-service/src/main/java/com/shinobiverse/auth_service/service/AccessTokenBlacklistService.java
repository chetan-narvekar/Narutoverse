package com.shinobiverse.auth_service.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;

@Service
@RequiredArgsConstructor
@Slf4j
public class AccessTokenBlacklistService {

    private static final String KEY_PREFIX = "auth:revoked-jti:";

    private final StringRedisTemplate redisTemplate;
    private final JwtDecoder jwtDecoder;

    public void revoke(String accessToken) {

        if (accessToken == null || accessToken.isBlank()) {
            return;
        }

        try {
            Jwt jwt = jwtDecoder.decode(accessToken);

            String jwtId = jwt.getId();
            Instant expiresAt = jwt.getExpiresAt();

            if (jwtId == null || expiresAt == null) {
                log.warn("Cannot revoke JWT without jti or expiration");
                return;
            }

            Duration ttl = Duration.between(Instant.now(), expiresAt);

            if (ttl.isNegative() || ttl.isZero()) {
                return;
            }

            redisTemplate.opsForValue().set(
                    KEY_PREFIX + jwtId,
                    "revoked",
                    ttl
            );

            log.info("Access token revoked for user: {}", jwt.getSubject());

        } catch (JwtException exception) {
            // An expired or invalid access token is already unusable.
            // Refresh-token revocation can still complete.
            log.debug("Access token was not added to blacklist: {}",
                    exception.getClass().getSimpleName());
        }
    }

    public boolean isRevoked(String jwtId) {

        if (jwtId == null || jwtId.isBlank()) {
            return false;
        }

        return Boolean.TRUE.equals(
                redisTemplate.hasKey(KEY_PREFIX + jwtId)
        );
    }
}
