package com.shinobiverse.api_gateway.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.ReactiveStringRedisTemplate;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusReactiveJwtDecoder;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;

@Configuration
public class JwtConfig {

    private static final String KEY_PREFIX = "auth:revoked-jti:";

    @Value("${security.jwt.secret}")
    private String secret;

    @Value("${security.jwt.issuer}")
    private String issuer;

    @Bean
    public ReactiveJwtDecoder jwtDecoder(
            @Value("${security.jwt.secret}") String secret,
            ReactiveStringRedisTemplate redisTemplate
    ) {

        byte[] decodedSecret = Base64.getDecoder().decode(secret);

        if (decodedSecret.length < 32) {
            throw new IllegalStateException(
                    "JWT secret must contain at least 32 bytes"
            );
        }

        SecretKey key = new SecretKeySpec(
                decodedSecret,
                "HmacSHA256"
        );

        NimbusReactiveJwtDecoder delegate = NimbusReactiveJwtDecoder
                .withSecretKey(key)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();

        delegate.setJwtValidator(
                JwtValidators.createDefaultWithIssuer(issuer)
        );

        return token -> delegate.decode(token)
                .flatMap(jwt -> checkBlacklist(jwt, redisTemplate));
    }

    private reactor.core.publisher.Mono<Jwt> checkBlacklist(
            Jwt jwt,
            ReactiveStringRedisTemplate redisTemplate
    ) {

        String jwtId = jwt.getId();

        if (jwtId == null || jwtId.isBlank()) {
            return reactor.core.publisher.Mono.error(
                    new JwtException("JWT ID is missing")
            );
        }

        return redisTemplate.hasKey(KEY_PREFIX + jwtId)
                .flatMap(revoked -> {

                    if (Boolean.TRUE.equals(revoked)) {
                        return reactor.core.publisher.Mono.error(
                                new JwtException("Access token has been revoked")
                        );
                    }

                    return reactor.core.publisher.Mono.just(jwt);
                });
    }
}
