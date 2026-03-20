package kov.effectivemobilebank.service.impl;

import kov.effectivemobilebank.dto.request.LoginRequest;
import kov.effectivemobilebank.dto.request.RegisterRequest;
import kov.effectivemobilebank.dto.request.TokenRefreshRequest;
import kov.effectivemobilebank.dto.response.JwtResponse;
import kov.effectivemobilebank.model.entity.RefreshToken;
import kov.effectivemobilebank.model.entity.User;
import kov.effectivemobilebank.model.enums.Role;
import kov.effectivemobilebank.repository.RefreshTokenRepository;
import kov.effectivemobilebank.repository.UserRepository;
import kov.effectivemobilebank.service.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private RefreshTokenRepository refreshTokenRepository;
    @Mock
    private JwtService jwtService;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private AuthenticationManager authenticationManager;

    @InjectMocks
    private AuthServiceImpl authService;

    private User user;
    private RefreshToken refreshToken;
    private final UUID userId = UUID.randomUUID();
    private final String refreshTokenString = "refresh.token.string";
    private final String accessTokenString = "access.token.string";

    @BeforeEach
    void setUp() {
        user = User.builder()
                .id(userId)
                .username("testuser")
                .email("test@example.com")
                .password("encodedPassword")
                .role(Role.USER)
                .build();

        refreshToken = RefreshToken.builder()
                .token(refreshTokenString)
                .user(user)
                .expiresAt(Instant.now().plusSeconds(3600))
                .revoked(false)
                .build();
    }

    @Test
    @DisplayName("Login - Success")
    void login_Success() {
        LoginRequest request = new LoginRequest("testuser", "password");

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class))).thenReturn(null);
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));
        when(jwtService.generateRefreshToken(any(User.class), any(Instant.class), any(Instant.class))).thenReturn(refreshTokenString);
        when(jwtService.generateAccessToken(any(User.class), any(RefreshToken.class), any(Instant.class), any(Instant.class))).thenReturn(accessTokenString);
        when(refreshTokenRepository.save(any(RefreshToken.class))).thenReturn(refreshToken);

        JwtResponse response = authService.login(request);

        assertNotNull(response);
        assertEquals(accessTokenString, response.accessToken());
        assertEquals(refreshTokenString, response.refreshToken());
        
        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
        verify(refreshTokenRepository).save(any(RefreshToken.class));
    }

    @Test
    @DisplayName("Register - Success")
    void register_Success() {
        RegisterRequest request = new RegisterRequest("newuser", "new@example.com", "password");

        when(userRepository.findByUsername("newuser")).thenReturn(Optional.empty());
        when(userRepository.findByEmail("new@example.com")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("password")).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User u = invocation.getArgument(0);
            u.setId(UUID.randomUUID());
            return u;
        });
        when(jwtService.generateRefreshToken(any(User.class), any(Instant.class), any(Instant.class))).thenReturn(refreshTokenString);
        when(jwtService.generateAccessToken(any(User.class), any(RefreshToken.class), any(Instant.class), any(Instant.class))).thenReturn(accessTokenString);

        JwtResponse response = authService.register(request);

        assertNotNull(response);
        assertEquals(accessTokenString, response.accessToken());
        verify(userRepository).save(any(User.class));
        verify(refreshTokenRepository).save(any(RefreshToken.class));
    }

    @Test
    @DisplayName("Refresh Token - Success")
    void refreshToken_Success() {
        when(refreshTokenRepository.findByToken(refreshTokenString)).thenReturn(Optional.of(refreshToken));
        when(jwtService.tokenIsValid(refreshTokenString)).thenReturn(true);
        when(jwtService.generateAccessToken(any(User.class), any(RefreshToken.class), any(Instant.class), any(Instant.class))).thenReturn("new.access.token");

        JwtResponse response = authService.refreshToken(refreshTokenString);

        assertNotNull(response);
        assertEquals("new.access.token", response.accessToken());
    }

    @Test
    @DisplayName("Logout - Revokes Token")
    void logout_Success() {
        TokenRefreshRequest request = new TokenRefreshRequest(refreshTokenString);
        when(refreshTokenRepository.findByToken(refreshTokenString)).thenReturn(Optional.of(refreshToken));

        authService.logout(request);

        assertTrue(refreshToken.isRevoked());
        verify(refreshTokenRepository).save(refreshToken);
    }
}
