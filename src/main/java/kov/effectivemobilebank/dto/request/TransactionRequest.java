package kov.effectivemobilebank.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.UUID;

public record TransactionRequest(
        @NotNull(message = "Source card ID cannot be null")
        UUID fromCardId,

        @NotNull(message = "Destination card ID cannot be null")
        UUID toCardId,

        @NotNull(message = "Amount cannot be null")
        @DecimalMin(value = "0.01", message = "Transfer amount must be positive")
        BigDecimal amount,

        @Size(max = 255)
        String description
) {}

