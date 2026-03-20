package kov.effectivemobilebank.service.impl;

import kov.effectivemobilebank.dto.response.CardResponse;
import kov.effectivemobilebank.dto.request.CreateCardRequest;
import kov.effectivemobilebank.exception.UserNotFoundException;
import kov.effectivemobilebank.model.entity.Card;
import kov.effectivemobilebank.model.entity.CustomUserDetails;
import kov.effectivemobilebank.model.entity.User;
import kov.effectivemobilebank.model.enums.CardStatus;
import kov.effectivemobilebank.model.enums.Role;
import kov.effectivemobilebank.repository.CardRepository;
import kov.effectivemobilebank.repository.UserRepository;
import kov.effectivemobilebank.service.CardService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.Random;
import java.util.UUID;


@Service
@RequiredArgsConstructor
public class CardServiceImpl implements CardService {

    private final CardRepository cardRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public Page<CardResponse> getAllCards(Pageable pageable, CardStatus status, UserDetails userDetails) {
        CustomUserDetails customUserDetails = (CustomUserDetails) userDetails;
        User user = customUserDetails.user();

        Page<Card> page;

        if (user.getRole() == Role.ADMIN) {
            if (status != null) {
                page = cardRepository.findAllByStatus(status, pageable);
            } else {
                page = cardRepository.findAll(pageable);
            }
        } else {
            // USER role
            if (status != null) {
                page = cardRepository.findAllByStatusAndUserId(status, user.getId(), pageable);
            } else {
                page = cardRepository.findAllByUserId(user.getId(), pageable);
            }
        }

        return page.map(this::mapToResponse);
    }

    @Override
    @Transactional
    public CardResponse createCard(CreateCardRequest createCardRequest) {
        User user = userRepository.findById(createCardRequest.userId())
                .orElseThrow(() -> new UserNotFoundException("User not found: " + createCardRequest.userId()));

        String rawNumber = generateCardNumber();
        String maskedNumber = maskCardNumber(rawNumber);
        String encryptedNumber = "ENC_" + rawNumber; 

        Card card = Card.builder()
                .user(user)
                .balance(createCardRequest.initialBalance())
                .status(CardStatus.ACTIVE)
                .expiryDate(LocalDate.now().plusYears(3))
                .ownerName(user.getUsername())
                .encryptedNumber(encryptedNumber)
                .maskedNumber(maskedNumber)
                .build();
        
        card = cardRepository.save(card);
        return mapToResponse(card);
    }

    @Override
    @Transactional(readOnly = true)
    public CardResponse getCard(UUID id, UserDetails userDetails) {
        Card card = cardRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Card not found"));
        
        checkAccess(card, userDetails);
        
        return mapToResponse(card);
    }

    @Override
    @Transactional
    public CardResponse updateCardStatus(UUID cardId, CardStatus status, UserDetails userDetails) {
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new IllegalArgumentException("Card not found"));
        
        CustomUserDetails customUserDetails = (CustomUserDetails) userDetails;
        User user = customUserDetails.user();

        if (user.getRole() == Role.USER) {
            if (!card.getUser().getId().equals(user.getId())) {
                throw new AccessDeniedException("Access denied");
            }
            if (status != CardStatus.BLOCKED) {
                throw new AccessDeniedException("Users can only block their cards");
            }
        }

        card.setStatus(status);
        cardRepository.save(card);
        
        return mapToResponse(card);
    }

    private void checkAccess(Card card, UserDetails userDetails) {
        CustomUserDetails customUserDetails = (CustomUserDetails) userDetails;
        User user = customUserDetails.user();

        if (user.getRole() != Role.ADMIN && !card.getUser().getId().equals(user.getId())) {
             throw new AccessDeniedException("Access denied");
        }
    }

    private CardResponse mapToResponse(Card card) {
        return new CardResponse(
                card.getId(),
                card.getMaskedNumber(),
                card.getOwnerName(),
                card.getExpiryDate(),
                card.getStatus(),
                card.getBalance(),
                card.getUser().getId()
        );
    }

    private String generateCardNumber() {
        StringBuilder sb = new StringBuilder("4000");
        Random random = new Random();
        for (int i = 0; i < 12; i++) {
            sb.append(random.nextInt(10));
        }
        return sb.toString();
    }

    private String maskCardNumber(String raw) {
        if (raw == null || raw.length() < 4) return "****";
        return "**** **** **** " + raw.substring(raw.length() - 4);
    }
}
