package kov.effectivemobilebank.service.impl;

import kov.effectivemobilebank.dto.CardResponseDTO;
import kov.effectivemobilebank.dto.CreateCardRequest;
import kov.effectivemobilebank.model.enums.CardStatus;
import kov.effectivemobilebank.service.CardService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;


@Service
public class CardServiceImpl implements CardService {
    @Override
    public Page<CardResponseDTO> getAllCards(Pageable pageable, CardStatus status, UserDetails userDetails) {

    }

    @Override
    public CardResponseDTO createCard(CreateCardRequest createCardRequest) {

    }

    @Override
    public CardResponseDTO updateCardStatus(Long cardId, CardStatus status, UserDetails userDetails) {

    }
}

