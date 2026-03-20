package kov.effectivemobilebank.service.impl;

import kov.effectivemobilebank.dto.response.CardResponse;
import kov.effectivemobilebank.dto.request.CreateCardRequest;
import kov.effectivemobilebank.model.enums.CardStatus;
import kov.effectivemobilebank.repository.CardRepository;
import kov.effectivemobilebank.repository.UserRepository;
import kov.effectivemobilebank.service.CardService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;


@Service
@RequiredArgsConstructor
public class CardServiceImpl implements CardService {

    private final CardRepository cardRepository;
    private final UserRepository userRepository;

    @Override
    public Page<CardResponse> getAllCards(Pageable pageable, CardStatus status, UserDetails userDetails) {
        return null;
    }

    @Override
    public CardResponse createCard(CreateCardRequest createCardRequest) {
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public CardResponse getCard(UUID id, UserDetails userDetails) {
        return null;
    }

    @Override
    public CardResponse updateCardStatus(UUID cardId, CardStatus status, UserDetails userDetails) {
        return null;
    }
}
