package kov.effectivemobilebank.dto.response;

import kov.effectivemobilebank.model.enums.Role;
import kov.effectivemobilebank.model.enums.UserStatus;

import java.util.UUID;

public record UserResponse(
        UUID id,
        String username,
        String email,
        Role role,
        UserStatus status
) {}

