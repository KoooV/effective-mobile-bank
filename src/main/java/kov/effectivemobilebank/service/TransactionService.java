package kov.effectivemobilebank.service;

import kov.effectivemobilebank.dto.request.TransactionRequest;
import org.springframework.security.core.userdetails.UserDetails;

public interface TransactionService {
    void transfer(TransactionRequest request, UserDetails userDetails);
}

