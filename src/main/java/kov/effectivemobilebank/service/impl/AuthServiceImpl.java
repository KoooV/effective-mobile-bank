package kov.effectivemobilebank.service.impl;

import kov.effectivemobilebank.dto.response.JwtResponse;
import kov.effectivemobilebank.dto.request.LoginRequest;
import kov.effectivemobilebank.dto.request.RegisterRequest;
import kov.effectivemobilebank.dto.request.TokenRefreshRequest;
import kov.effectivemobilebank.exception.UserNotFoundException;
import kov.effectivemobilebank.model.entity.RefreshToken;
import kov.effectivemobilebank.model.entity.User;
import kov.effectivemobilebank.model.enums.Role;
import kov.effectivemobilebank.model.enums.UserStatus;
import kov.effectivemobilebank.repository.RefreshTokenRepository;
import kov.effectivemobilebank.repository.UserRepository;
import kov.effectivemobilebank.service.AuthService;
import kov.effectivemobilebank.service.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;

    @Override
    @Transactional
    public JwtResponse login(LoginRequest loginRequest) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.username(),
                        loginRequest.password()
                )
        );

        User user = userRepository.findByUsername(loginRequest.username())
                .orElseThrow(() -> new UserNotFoundException("User not found: " + loginRequest.username()));


        Instant now = Instant.now();
        Instant refreshTokenExpiration = now.plus(30, ChronoUnit.DAYS); // Example: 30 days
        String refreshTokenString = jwtService.generateRefreshToken(user, now, refreshTokenExpiration);

        RefreshToken refreshToken = RefreshToken.builder()
                .user(user)
                .token(refreshTokenString)
                .tokenVersion(1L)
                .expiresAt(refreshTokenExpiration)
                .revoked(false)
                .build();
        
        refreshTokenRepository.save(refreshToken);

        Instant accessTokenExpiration = now.plus(15, ChronoUnit.MINUTES);
        String accessToken = jwtService.generateAccessToken(user, refreshToken, now, accessTokenExpiration);

        return new JwtResponse(
                accessToken,
                refreshTokenString,
                user.getId(),
                user.getUsername()
        );
    }

    @Override
    @Transactional
    public void logout(TokenRefreshRequest tokenRefreshRequest) {
        String token = tokenRefreshRequest.refreshToken();
        refreshTokenRepository.findByToken(token)
                .ifPresent(refreshToken -> {
                    refreshToken.setRevoked(true);
                    refreshTokenRepository.save(refreshToken);
                });
    }

    @Override
    public String extractBearerToken(String authorizationHeader) {
        if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
            return authorizationHeader.substring(7);
        }
        return null;
    }

    @Override
    @Transactional
    public JwtResponse register(RegisterRequest request) {
        if (userRepository.findByUsername(request.username()).isPresent()) {
            throw new IllegalArgumentException("Username already exists");
        }
        if (userRepository.findByEmail(request.email()).isPresent()) {
            throw new IllegalArgumentException("Email already exists");
        }

        User user = User.builder()
                .username(request.username())
                .email(request.email())
                .password(passwordEncoder.encode(request.password()))
                .role(Role.USER)
                .status(UserStatus.ACTIVE)
                .build();
        
        user = userRepository.save(user);

        Instant now = Instant.now();
        Instant refreshTokenExpiration = now.plus(30, ChronoUnit.DAYS);
        String refreshTokenString = jwtService.generateRefreshToken(user, now, refreshTokenExpiration);

        RefreshToken refreshToken = RefreshToken.builder()
                .user(user)
                .token(refreshTokenString)
                .tokenVersion(1L)
                .expiresAt(refreshTokenExpiration)
                .revoked(false)
                .build();

        refreshTokenRepository.save(refreshToken);

        Instant accessTokenExpiration = now.plus(15, ChronoUnit.MINUTES);
        String accessToken = jwtService.generateAccessToken(user, refreshToken, now, accessTokenExpiration);

        return new JwtResponse(
                accessToken,
                refreshTokenString,
                user.getId(),
                user.getUsername()
        );
    }

    @Override
    @Transactional
    public JwtResponse refreshToken(String requestRefreshToken) {
        RefreshToken refreshToken = refreshTokenRepository.findByToken(requestRefreshToken)
                .orElseThrow(() -> new IllegalArgumentException("Refresh token not found"));

        if (refreshToken.isRevoked()) {
            throw new IllegalArgumentException("Refresh token is revoked");
        }
        
        if (refreshToken.isExpired()) {
             throw new IllegalArgumentException("Refresh token is expired");
        }
        
        if (!jwtService.tokenIsValid(requestRefreshToken)) {
             throw new IllegalArgumentException("Invalid refresh token signature");
        }

        User user = refreshToken.getUser();
        Instant now = Instant.now();
        Instant accessTokenExpiration = now.plus(15, ChronoUnit.MINUTES);

        
        String accessToken = jwtService.generateAccessToken(user, refreshToken, now, accessTokenExpiration);

        return new JwtResponse(
                accessToken,
                requestRefreshToken,
                user.getId(),
                user.getUsername()
        );
    }
}
