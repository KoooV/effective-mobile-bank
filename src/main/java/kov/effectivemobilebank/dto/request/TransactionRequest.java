package kov.effectivemobilebank.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record TransactionRequest(
        @NotBlank(message = "Origin card number cannot be blank")
        @Size(min = 16, max = 19, message = "Card number must be between 16 and 19 characters")
        String fromCardNumber,

        @NotBlank(message = "Destination card number cannot be blank")
        @Size(min = 16, max = 19, message = "Card number must be between 16 and 19 characters")
        String toCardNumber,

        @NotNull(message = "Amount cannot be null")
        @DecimalMin(value = "0.01", message = "Transfer amount must be positive")
        BigDecimal amount,

        @Size(max = 50)
        String description
) {}

