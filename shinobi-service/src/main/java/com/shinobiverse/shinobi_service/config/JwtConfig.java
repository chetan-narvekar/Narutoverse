package com.shinobiverse.shinobi_service.config;


import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import java.util.Base64;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.oauth2.core.*;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;

@Configuration
public class JwtConfig {


    @Bean
    public JwtDecoder jwtDecoder(
            @Value("${security.jwt.secret}") String secret,
            @Value("${security.jwt.issuer}") String issuer,
            StringRedisTemplate redisTemplate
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

        NimbusJwtDecoder delegate = NimbusJwtDecoder
                .withSecretKey(key)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();

        delegate.setJwtValidator(
                JwtValidators.createDefaultWithIssuer(issuer)
        );

        return token -> {

            Jwt jwt = delegate.decode(token);

            String jwtId = jwt.getId();

            if (jwtId == null || jwtId.isBlank()) {
                throw new JwtException("JWT ID is missing");
            }

            Boolean revoked = redisTemplate.hasKey(
                    "auth:revoked-jti:" + jwtId
            );

            if (Boolean.TRUE.equals(revoked)) {
                throw new JwtException("Access token has been revoked");
            }

            return jwt;
        };
    }

}
