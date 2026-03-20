package kov.effectivemobilebank.service.impl;

import kov.effectivemobilebank.dto.request.CreateCardRequest;
import kov.effectivemobilebank.dto.response.CardResponse;
import kov.effectivemobilebank.model.entity.Card;
import kov.effectivemobilebank.model.entity.CustomUserDetails;
import kov.effectivemobilebank.model.entity.User;
import kov.effectivemobilebank.model.enums.CardStatus;
import kov.effectivemobilebank.model.enums.Role;
import kov.effectivemobilebank.repository.CardRepository;
import kov.effectivemobilebank.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CardServiceImplTest {

    @Mock
    private CardRepository cardRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CardServiceImpl cardService;

    private User adminUser;
    private User regularUser;
    private User otherUser;
    private CustomUserDetails adminUserDetails;
    private CustomUserDetails regularUserDetails;
    private Card regularUserCard;
    private Card otherUserCard;

    private final UUID adminId = UUID.randomUUID();
    private final UUID userId = UUID.randomUUID();
    private final UUID otherUserId = UUID.randomUUID();
    private final UUID cardId = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        adminUser = User.builder().id(adminId).username("admin").role(Role.ADMIN).build();
        regularUser = User.builder().id(userId).username("user").role(Role.USER).build();
        otherUser = User.builder().id(otherUserId).username("other").role(Role.USER).build();

        adminUserDetails = new CustomUserDetails(adminUser);
        regularUserDetails = new CustomUserDetails(regularUser);

        regularUserCard = Card.builder()
                .id(cardId)
                .user(regularUser)
                .status(CardStatus.ACTIVE)
                .balance(BigDecimal.valueOf(1000))
                .maskedNumber("**** **** **** 1234")
                .ownerName("user")
                .expiryDate(LocalDate.now().plusYears(1))
                .build();

        otherUserCard = Card.builder()
                .id(UUID.randomUUID())
                .user(otherUser)
                .status(CardStatus.ACTIVE)
                .build();
    }

    @Test
    @DisplayName("Create Card - Success (Admin)")
    void createCard_ShouldReturnNewCardResponse() {
        CreateCardRequest request = new CreateCardRequest(userId, BigDecimal.valueOf(500));
        when(userRepository.findById(userId)).thenReturn(Optional.of(regularUser));
        when(cardRepository.save(any(Card.class))).thenAnswer(invocation -> {
            Card c = invocation.getArgument(0);
            c.setId(UUID.randomUUID());
            return c;
        });

        CardResponse response = cardService.createCard(request);

        assertNotNull(response);
        assertEquals(userId, response.userId());
        assertEquals(BigDecimal.valueOf(500), response.balance());
        verify(cardRepository).save(any(Card.class));
    }

    @Test
    @DisplayName("Get All Cards - Admin sees all")
    void getAllCards_Admin_ShouldCallFindAll() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Card> cardPage = new PageImpl<>(List.of(regularUserCard));
        when(cardRepository.findAll(pageable)).thenReturn(cardPage);

        Page<CardResponse> result = cardService.getAllCards(pageable, null, adminUserDetails);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        verify(cardRepository).findAll(pageable);
    }
    
    @Test
    @DisplayName("Get All Cards - User sees own")
    void getAllCards_User_ShouldCallFindAllByUserId() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Card> cardPage = new PageImpl<>(List.of(regularUserCard));
        when(cardRepository.findAllByUserId(userId, pageable)).thenReturn(cardPage);

        Page<CardResponse> result = cardService.getAllCards(pageable, null, regularUserDetails);

        assertEquals(1, result.getTotalElements());
        verify(cardRepository).findAllByUserId(userId, pageable);
    }

    @Test
    @DisplayName("Get Card - Admin can access any card")
    void getCard_Admin_Success() {
        when(cardRepository.findById(cardId)).thenReturn(Optional.of(regularUserCard));

        CardResponse response = cardService.getCard(cardId, adminUserDetails);

        assertNotNull(response);
        assertEquals(cardId, response.id());
    }

    @Test
    @DisplayName("Get Card - User can access own card")
    void getCard_User_Own_Success() {
        when(cardRepository.findById(cardId)).thenReturn(Optional.of(regularUserCard));

        CardResponse response = cardService.getCard(cardId, regularUserDetails);

        assertEquals(cardId, response.id());
    }

    @Test
    @DisplayName("Get Card - User cannot access other card")
    void getCard_User_Other_ThrowAccessDenied() {
        when(cardRepository.findById(any())).thenReturn(Optional.of(otherUserCard));

        assertThrows(AccessDeniedException.class, () -> cardService.getCard(otherUserCard.getId(), regularUserDetails));
    }

    @Test
    @DisplayName("Update Card Status - Admin can set any status")
    void updateCardStatus_Admin_AnyStatus() {
        when(cardRepository.findById(cardId)).thenReturn(Optional.of(regularUserCard));
        when(cardRepository.save(any(Card.class))).thenAnswer(invocation -> invocation.getArgument(0));

        CardResponse response = cardService.updateCardStatus(cardId, CardStatus.EXPIRED, adminUserDetails);

        assertEquals(CardStatus.EXPIRED, response.status());
    }

    @Test
    @DisplayName("Update Card Status - User can BLOCK own card")
    void updateCardStatus_User_BlockOwn() {
        when(cardRepository.findById(cardId)).thenReturn(Optional.of(regularUserCard));
        when(cardRepository.save(any(Card.class))).thenAnswer(invocation -> invocation.getArgument(0));

        CardResponse response = cardService.updateCardStatus(cardId, CardStatus.BLOCKED, regularUserDetails);

        assertEquals(CardStatus.BLOCKED, response.status());
    }

    @Test
    @DisplayName("Update Card Status - User cannot UNBLOCK own card")
    void updateCardStatus_User_UnblockOwn_ThrowAccessDenied() {
        regularUserCard.setStatus(CardStatus.BLOCKED);
        when(cardRepository.findById(cardId)).thenReturn(Optional.of(regularUserCard));

        assertThrows(AccessDeniedException.class, () -> 
            cardService.updateCardStatus(cardId, CardStatus.ACTIVE, regularUserDetails)
        );
    }
}

