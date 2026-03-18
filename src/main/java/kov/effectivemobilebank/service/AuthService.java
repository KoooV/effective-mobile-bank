package kov.effectivemobilebank.service;

import jakarta.validation.Valid;
import kov.effectivemobilebank.dto.JwtResponse;
import kov.effectivemobilebank.dto.LoginRequest;
import kov.effectivemobilebank.dto.RegisterRequest;

public interface AuthService {
    JwtResponse login(LoginRequest loginRequest);

    void logout(TokenRefreshRequest tokenRefreshRequest);

    String extractBearerToken(String authorizationHeader);

    JwtResponse register(RegisterRequest request);

    JwtResponse refreshToken(String refreshToken);
}

