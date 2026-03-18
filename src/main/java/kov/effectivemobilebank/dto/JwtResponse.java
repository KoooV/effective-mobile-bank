package kov.effectivemobilebank.dto;

import java.util.UUID;

public record JwtResponse(
        String accessToken,
        @Deprecated
        String tokenType,
        UUID userId,
        String username
) {
    public JwtResponse(String accessToken, UUID userId, String username) {
        this(accessToken, "Bearer", userId, username);
    }
}

