package kov.effectivemobilebank.service;

import kov.effectivemobilebank.dto.TransferRequest;
import org.springframework.security.core.userdetails.UserDetails;

public interface TransactionService {
    void transfer(TransferRequest request, UserDetails userDetails);
}

