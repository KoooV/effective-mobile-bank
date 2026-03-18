package kov.effectivemobilebank.service.impl;

import kov.effectivemobilebank.dto.TransferRequest;
import kov.effectivemobilebank.service.TransactionService;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

@Service
public class TransactionServiceImpl implements TransactionService {
    @Override
    public void transfer(TransferRequest request, UserDetails userDetails) {

    }
}

