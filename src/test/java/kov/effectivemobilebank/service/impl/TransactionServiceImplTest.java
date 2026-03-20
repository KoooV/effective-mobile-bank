package kov.effectivemobilebank.service.impl;

import kov.effectivemobilebank.dto.request.TransactionRequest;
import kov.effectivemobilebank.dto.response.TransactionResponse;
import kov.effectivemobilebank.model.entity.Card;
import kov.effectivemobilebank.model.entity.CustomUserDetails;
import kov.effectivemobilebank.model.entity.Transaction;
import kov.effectivemobilebank.model.entity.User;
import kov.effectivemobilebank.model.enums.CardStatus;
import kov.effectivemobilebank.model.enums.Role;
import kov.effectivemobilebank.model.enums.TransactionStatus;
import kov.effectivemobilebank.repository.CardRepository;
import kov.effectivemobilebank.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceImplTest {

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private CardRepository cardRepository;

    @InjectMocks
    private TransactionServiceImpl transactionService;

    private User user;
    private CustomUserDetails userDetails;
    private Card fromCard;
    private Card toCard;
    private TransactionRequest request;

    private final UUID userId = UUID.randomUUID();
    private final UUID fromCardId = UUID.randomUUID();
    private final UUID toCardId = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        user = User.builder().id(userId).username("user").role(Role.USER).build();
        userDetails = new CustomUserDetails(user);

        fromCard = Card.builder()
                .id(fromCardId)
                .user(user)
                .balance(BigDecimal.valueOf(1000))
                .status(CardStatus.ACTIVE)
                .maskedNumber("**1111")
                .ownerName("User")
                .build();

        toCard = Card.builder()
                .id(toCardId)
                .user(user)
                .balance(BigDecimal.valueOf(500))
                .status(CardStatus.ACTIVE)
                .maskedNumber("**2222")
                .ownerName("User")
                .build();

        request = new TransactionRequest(
                fromCardId,
                toCardId,
                BigDecimal.valueOf(100),
                "Transfer"
        );
    }

    @Test
    @DisplayName("Transfer - Success")
    void transfer_Success() {
        when(cardRepository.findById(fromCardId)).thenReturn(Optional.of(fromCard));
        when(cardRepository.findById(toCardId)).thenReturn(Optional.of(toCard));
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(invocation -> {
            Transaction t = invocation.getArgument(0);
            t.setId(UUID.randomUUID());
            return t;
        });

        TransactionResponse response = transactionService.transfer(request, userDetails);

        assertNotNull(response);
        assertEquals(TransactionStatus.SUCCESS, response.status());
        assertEquals(BigDecimal.valueOf(900), fromCard.getBalance());
        assertEquals(BigDecimal.valueOf(600), toCard.getBalance());
        
        verify(cardRepository, times(2)).save(any(Card.class));
        verify(transactionRepository).save(any(Transaction.class));
    }

    @Test
    @DisplayName("Transfer - Fail when source card not owned by user")
    void transfer_SourceNotOwned_ThrowAccessDenied() {
        User otherUser = User.builder().id(UUID.randomUUID()).build();
        fromCard.setUser(otherUser);

        when(cardRepository.findById(fromCardId)).thenReturn(Optional.of(fromCard));
        when(cardRepository.findById(toCardId)).thenReturn(Optional.of(toCard));

        assertThrows(AccessDeniedException.class, () -> transactionService.transfer(request, userDetails));
    }

    @Test
    @DisplayName("Transfer - Fail when destination card not owned by user")
    void transfer_DestNotOwned_ThrowAccessDenied() {
        User otherUser = User.builder().id(UUID.randomUUID()).build();
        toCard.setUser(otherUser);

        when(cardRepository.findById(fromCardId)).thenReturn(Optional.of(fromCard));
        when(cardRepository.findById(toCardId)).thenReturn(Optional.of(toCard));

        assertThrows(AccessDeniedException.class, () -> transactionService.transfer(request, userDetails));
    }

    @Test
    @DisplayName("Transfer - Fail when source card blocked")
    void transfer_SourceBlocked_ThrowIllegalArgument() {
        fromCard.setStatus(CardStatus.BLOCKED);
        when(cardRepository.findById(fromCardId)).thenReturn(Optional.of(fromCard));
        when(cardRepository.findById(toCardId)).thenReturn(Optional.of(toCard));

        assertThrows(IllegalArgumentException.class, () -> transactionService.transfer(request, userDetails));
    }

    @Test
    @DisplayName("Transfer - Fail when insufficient funds")
    void transfer_InsufficientFunds_ThrowIllegalArgument() {
        fromCard.setBalance(BigDecimal.valueOf(50)); // Less than 100
        when(cardRepository.findById(fromCardId)).thenReturn(Optional.of(fromCard));
        when(cardRepository.findById(toCardId)).thenReturn(Optional.of(toCard));

        assertThrows(IllegalArgumentException.class, () -> transactionService.transfer(request, userDetails));
    }
}

