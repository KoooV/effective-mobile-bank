package kov.effectivemobilebank.service.impl;

import kov.effectivemobilebank.dto.response.JwtResponse;
import kov.effectivemobilebank.dto.request.LoginRequest;
import kov.effectivemobilebank.dto.request.RegisterRequest;
import kov.effectivemobilebank.dto.request.TokenRefreshRequest;
import kov.effectivemobilebank.service.AuthService;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService {
    @Override
    public JwtResponse login(LoginRequest loginRequest) {
        return null;
    }

    @Override
    public void logout(TokenRefreshRequest tokenRefreshRequest) {

    }

    @Override
    public String extractBearerToken(String authorizationHeader) {
        if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
            return authorizationHeader.substring(7);
        }
        return null;
    }

    @Override
    public JwtResponse register(RegisterRequest request) {
        return null;
    }

    @Override
    public JwtResponse refreshToken(String refreshToken) {
        return null;
    }
}
