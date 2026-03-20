package kov.effectivemobilebank.service;

import kov.effectivemobilebank.dto.request.TransactionRequest;
import kov.effectivemobilebank.dto.response.TransactionResponse;
import org.springframework.security.core.userdetails.UserDetails;

public interface TransactionService {
    TransactionResponse transfer(TransactionRequest request, UserDetails userDetails);
}

