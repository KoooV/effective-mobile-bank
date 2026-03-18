package kov.effectivemobilebank.service;

import kov.effectivemobilebank.dto.JwtResponse;
import kov.effectivemobilebank.dto.LoginRequest;

public interface AuthService {
    JwtResponse login(LoginRequest loginRequest);
}

