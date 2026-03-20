package kov.effectivemobilebank.dto.response;

import kov.effectivemobilebank.model.enums.TransactionStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record TransactionResponse(
    UUID id,
    TransactionStatus status,
    String description,
    Instant timestamp,
    BigDecimal amount,
    UUID fromCardId,
    UUID toCardId
) {}
