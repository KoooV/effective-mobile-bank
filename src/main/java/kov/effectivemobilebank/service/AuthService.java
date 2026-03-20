package kov.effectivemobilebank.service;

import kov.effectivemobilebank.dto.response.JwtResponse;
import kov.effectivemobilebank.dto.request.LoginRequest;
import kov.effectivemobilebank.dto.request.RegisterRequest;
import kov.effectivemobilebank.dto.request.TokenRefreshRequest;

public interface AuthService {
    JwtResponse login(LoginRequest loginRequest);

    void logout(TokenRefreshRequest tokenRefreshRequest);

    String extractBearerToken(String authorizationHeader);

    JwtResponse register(RegisterRequest request);

    JwtResponse refreshToken(String refreshToken);
}
