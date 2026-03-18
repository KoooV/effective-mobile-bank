package kov.effectivemobilebank.service;

import kov.effectivemobilebank.dto.CardResponseDTO;
import kov.effectivemobilebank.dto.CreateCardRequest;
import kov.effectivemobilebank.model.enums.CardStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.userdetails.UserDetails;

public interface CardService {
    Page<CardResponseDTO> getAllCards(Pageable pageable, CardStatus status, UserDetails userDetails);
    CardResponseDTO createCard(CreateCardRequest createCardRequest);
    CardResponseDTO updateCardStatus(Long cardId, CardStatus status, UserDetails userDetails);
}

