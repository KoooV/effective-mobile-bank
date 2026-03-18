package kov.effectivemobilebank.service.impl;

import kov.effectivemobilebank.dto.JwtResponse;
import kov.effectivemobilebank.dto.LoginRequest;
import kov.effectivemobilebank.service.AuthService;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class AuthServiceImpl implements AuthService {
    @Override
    public JwtResponse login(LoginRequest loginRequest) {

    }
}

