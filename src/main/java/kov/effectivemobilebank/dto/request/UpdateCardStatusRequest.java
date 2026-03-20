package kov.effectivemobilebank.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import kov.effectivemobilebank.model.enums.CardStatus;

public record UpdateCardStatusRequest(
        @NotNull(message = "Status cannot be null")
        CardStatus status,

        @Size(max = 50, message = "Reason must be at most 50 characters")
        String reason
) {
}
