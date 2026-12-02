package com.shinobiverse.auth_service.service;

import com.shinobiverse.auth_service.entity.RefreshToken;
import com.shinobiverse.auth_service.entity.User;
import com.shinobiverse.auth_service.repository.RefreshTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final RefreshTokenFamilyRevocationService familyRevocationService;

    private final SecureRandom secureRandom = new SecureRandom();

    @Value("${security.jwt.refresh-expiration}")
    private long refreshExpiration;

    public record GeneratedRefreshToken(
            String rawToken,
            RefreshToken entity
    ) {}

    @Transactional
    public GeneratedRefreshToken createToken(
            User user,
            UUID tokenFamilyId
    ) {

        byte[] randomBytes = new byte[64];
        secureRandom.nextBytes(randomBytes);

        String rawToken = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);

        String tokenHash = hashToken(rawToken);

        RefreshToken refreshToken = RefreshToken.builder()
                .user(user)
                .tokenHash(tokenHash)
                .tokenFamilyId(tokenFamilyId)
                .expiresAt(Instant.now().plusSeconds(refreshExpiration))
                .build();

        RefreshToken savedToken =
                refreshTokenRepository.save(refreshToken);

        return new GeneratedRefreshToken(rawToken, savedToken);
    }

    @Transactional
    public RefreshToken validateAndRevoke(String rawToken) {

        String tokenHash = hashToken(rawToken);

        RefreshToken refreshToken = refreshTokenRepository
                .findByTokenHash(tokenHash)
                .orElseThrow(() ->
                        new BadCredentialsException("Invalid refresh token"));

        if (refreshToken.isRevoked()) {
            familyRevocationService.revokeFamily(
                    refreshToken.getTokenFamilyId()
            );

            throw new BadCredentialsException("Invalid refresh token");
        }

        if (refreshToken.isExpired()) {
            throw new BadCredentialsException("Invalid refresh token");
        }

        if (!refreshToken.getUser().isEnabled()) {
            throw new BadCredentialsException("Invalid refresh token");
        }

        refreshToken.setRevokedAt(Instant.now());

        return refreshToken;
    }

    private String hashToken(String rawToken) {

        try {
            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    rawToken.getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException(
                    "SHA-256 algorithm is unavailable", exception
            );
        }
    }

    @Transactional
    public void logout(String rawToken) {

        String tokenHash = hashToken(rawToken);

        RefreshToken refreshToken = refreshTokenRepository
                .findByTokenHash(tokenHash)
                .orElseThrow(() ->
                        new BadCredentialsException("Invalid refresh token")
                );

        if (refreshToken.isRevoked()) {
            return;
        }

        refreshToken.setRevokedAt(Instant.now());
    }

}
