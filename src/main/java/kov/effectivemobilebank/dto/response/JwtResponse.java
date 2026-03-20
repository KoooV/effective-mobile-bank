package kov.effectivemobilebank.dto.response;

import java.util.UUID;

public record JwtResponse(
        String accessToken,

        String refreshToken,
        @Deprecated
        String tokenType,
        UUID userId,
        String username
) {
    public JwtResponse(String accessToken, String refreshToken, UUID userId, String username) {
        this(accessToken, refreshToken, "Bearer", userId, username);
    }
}

