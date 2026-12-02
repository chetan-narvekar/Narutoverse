package com.shinobiverse.auth_service.service;

import com.shinobiverse.auth_service.dto.request.LoginRequest;
import com.shinobiverse.auth_service.dto.request.LogoutRequest;
import com.shinobiverse.auth_service.dto.request.RefreshRequest;
import com.shinobiverse.auth_service.dto.request.RegisterRequest;
import com.shinobiverse.auth_service.dto.response.RegisterResponse;
import com.shinobiverse.auth_service.dto.response.TokenResponse;

public interface AuthService {

    RegisterResponse register(RegisterRequest request);

    TokenResponse login(LoginRequest request);

    TokenResponse refresh(RefreshRequest request);

    void logout(LogoutRequest request);
}