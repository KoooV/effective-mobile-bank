package kov.effectivemobilebank.service.impl;

import kov.effectivemobilebank.dto.request.TransactionRequest;
import kov.effectivemobilebank.dto.response.TransactionResponse;
import kov.effectivemobilebank.model.entity.Card;
import kov.effectivemobilebank.model.entity.CustomUserDetails;
import kov.effectivemobilebank.model.entity.Transaction;
import kov.effectivemobilebank.model.entity.User;
import kov.effectivemobilebank.model.enums.CardStatus;
import kov.effectivemobilebank.model.enums.TransactionStatus;
import kov.effectivemobilebank.repository.CardRepository;
import kov.effectivemobilebank.repository.TransactionRepository;
import kov.effectivemobilebank.service.TransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class TransactionServiceImpl implements TransactionService {

    private final TransactionRepository transactionRepository;
    private final CardRepository cardRepository;

    @Override
    @Transactional
    public TransactionResponse transfer(TransactionRequest request, UserDetails userDetails) {
        CustomUserDetails customUserDetails = (CustomUserDetails) userDetails;
        User user = customUserDetails.user();

        Card fromCard = cardRepository.findById(request.fromCardId())
                .orElseThrow(() -> new IllegalArgumentException("Source card not found"));
        Card toCard = cardRepository.findById(request.toCardId())
                .orElseThrow(() -> new IllegalArgumentException("Destination card not found"));

        if (!fromCard.getUser().getId().equals(user.getId())) {
             throw new AccessDeniedException("Source card does not belong to user");
        }
        if (!toCard.getUser().getId().equals(user.getId())) {
             throw new AccessDeniedException("Destination card does not belong to user");
        }

        if (fromCard.getStatus() != CardStatus.ACTIVE) {
            throw new IllegalArgumentException("Source card is not active");
        }
        if (toCard.getStatus() != CardStatus.ACTIVE) {
            throw new IllegalArgumentException("Destination card is not active");
        }

        if (fromCard.getBalance().compareTo(request.amount()) < 0) {
            throw new IllegalArgumentException("Insufficient funds");
        }

        fromCard.setBalance(fromCard.getBalance().subtract(request.amount()));
        toCard.setBalance(toCard.getBalance().add(request.amount()));

        cardRepository.save(fromCard);
        cardRepository.save(toCard);

        Transaction transaction = Transaction.builder()
                .fromCard(fromCard)
                .toCard(toCard)
                .amount(request.amount())
                .status(TransactionStatus.SUCCESS)
                .description(request.description())
                .timestamp(Instant.now())
                .build();
        
        transaction = transactionRepository.save(transaction);

        return mapToResponse(transaction);
    }

    private TransactionResponse mapToResponse(Transaction transaction) {
        return new TransactionResponse(
                transaction.getId(),
                transaction.getStatus(),
                transaction.getDescription(),
                transaction.getTimestamp(),
                transaction.getAmount(),
                transaction.getFromCard().getId(),
                transaction.getToCard().getId()
        );
    }
}
