package kov.effectivemobilebank.dto.response;

import kov.effectivemobilebank.model.enums.CardStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record CardResponse(
        UUID id,
        String maskedNumber,
        String ownerName,
        LocalDate expiryDate,
        CardStatus status,
        BigDecimal balance,
        UUID userId
) {}
