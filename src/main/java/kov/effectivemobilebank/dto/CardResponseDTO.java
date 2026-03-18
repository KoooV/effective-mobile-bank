package kov.effectivemobilebank.dto;

import kov.effectivemobilebank.model.enums.CardStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record CardResponseDTO(
        Long id,
        String maskedNumber,
        String ownerName,
        LocalDate expiryDate,
        CardStatus status,
        BigDecimal balance,
        UUID userId
) {}

