package com.shinobiverse.auth_service.service.impl;


import com.shinobiverse.auth_service.config.JwtTokenService;
import com.shinobiverse.auth_service.dto.request.LoginRequest;
import com.shinobiverse.auth_service.dto.request.LogoutRequest;
import com.shinobiverse.auth_service.dto.request.RefreshRequest;
import com.shinobiverse.auth_service.dto.request.RegisterRequest;
import com.shinobiverse.auth_service.dto.response.RegisterResponse;
import com.shinobiverse.auth_service.dto.response.TokenResponse;
import com.shinobiverse.auth_service.entity.RefreshToken;
import com.shinobiverse.auth_service.entity.Role;
import com.shinobiverse.auth_service.entity.User;
import com.shinobiverse.auth_service.exceptions.UserAlreadyExistsException;
import com.shinobiverse.auth_service.repository.UserRepository;
import com.shinobiverse.auth_service.service.AccessTokenBlacklistService;
import com.shinobiverse.auth_service.service.AuthService;
import com.shinobiverse.auth_service.service.RefreshTokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenService jwtTokenService;
    private final RefreshTokenService refreshTokenService;
    private final AccessTokenBlacklistService accessTokenBlacklistService;

    @Value("${security.jwt.refresh-expiration}")
    private long refreshTokenExpiration;
    @Override
    @Transactional
    public RegisterResponse register(RegisterRequest request) {

        String username = request.username().trim();
        String email = request.email().trim().toLowerCase();

        if (userRepository.existsByUsername(username)) {
            throw new UserAlreadyExistsException(
                    "Username is already registered"
            );
        }

        if (userRepository.existsByEmail(email)) {
            throw new UserAlreadyExistsException(
                    "Email is already registered"
            );
        }

        if (request.password().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException(
                    "Password must not exceed 72 UTF-8 bytes"
            );
        }

        String encodedPassword =
                passwordEncoder.encode(request.password());

        User user = User.builder()
                .username(username)
                .email(email)
                .password(encodedPassword)
                .role(Role.USER)
                .enabled(true)
                .build();

        User savedUser = userRepository.save(user);

        return new RegisterResponse(
                savedUser.getId(),
                savedUser.getUsername(),
                savedUser.getEmail(),
                savedUser.getRole().name(),
                "User registered successfully"
        );
    }

    @Override
    @Transactional
    public TokenResponse login(LoginRequest request) {

        User user = userRepository.findByUsername(
                        request.username().trim()
                )
                .orElseThrow(() ->
                        new BadCredentialsException(
                                "Invalid username or password"
                        )
                );

        if (!user.isEnabled()
                || !passwordEncoder.matches(
                request.password(),
                user.getPassword()
        )) {
            throw new BadCredentialsException(
                    "Invalid username or password"
            );
        }

        UUID familyId = UUID.randomUUID();

        RefreshTokenService.GeneratedRefreshToken generated =
                refreshTokenService.createToken(user, familyId);

        return jwtTokenService.generateToken(
                user,
                generated.rawToken(),
                refreshTokenExpiration
        );
    }

    @Override
    @Transactional
    public TokenResponse refresh(RefreshRequest request) {

        RefreshToken oldToken = refreshTokenService.validateAndRevoke(
                request.refreshToken()
        );

        User user = oldToken.getUser();

        RefreshTokenService.GeneratedRefreshToken generated =
                refreshTokenService.createToken(
                        user,
                        oldToken.getTokenFamilyId()
                );

        return jwtTokenService.generateToken(
                user,
                generated.rawToken(),
                refreshTokenExpiration
        );
    }

    @Override
    public void logout(LogoutRequest request) {

        // Revoke the refresh token in PostgreSQL
        refreshTokenService.logout(request.refreshToken());

        // Revoke the access token in Redis
        accessTokenBlacklistService.revoke(request.accessToken());
    }

}