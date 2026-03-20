package kov.effectivemobilebank.dto.response;

import kov.effectivemobilebank.model.enums.TransactionStatus;

import java.math.BigDecimal;
import java.time.Instant;

public class TransactionResponse {
    TransactionStatus status;

    String description;

    Instant timestamp;

    BigDecimal amount;


}
