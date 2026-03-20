package kov.effectivemobilebank.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record CreateCardRequest(

        @NotNull(message = "User ID cannot be null")
        UUID userId,

        @DecimalMin(value = "0.00", message = "Initial balance must be non-negative")
        BigDecimal initialBalance
) {}
