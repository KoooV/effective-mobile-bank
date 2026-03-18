package kov.effectivemobilebank.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record CreateCardRequest(
        @NotBlank(message = "Card number cannot be blank")
        @Size(min = 16, max = 19, message = "Card number must be between 16 and 19 characters")
        String cardNumber,
        
        @NotBlank(message = "Owner name cannot be blank")
        String ownerName,
        
        @NotNull(message = "Expiry date cannot be null")
        @Future(message = "Expiry date must be in the future")
        LocalDate expiryDate,
        
        @NotNull(message = "User ID cannot be null")
        UUID userId,

        @DecimalMin(value = "0.00", message = "Initial balance must be non-negative")
        BigDecimal initialBalance
) {}

