package kov.effectivemobilebank.service;

import kov.effectivemobilebank.dto.response.CardResponse;
import kov.effectivemobilebank.dto.request.CreateCardRequest;
import kov.effectivemobilebank.model.enums.CardStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.UUID;

public interface CardService {
    Page<CardResponse> getAllCards(Pageable pageable, CardStatus status, UserDetails userDetails);
    CardResponse createCard(CreateCardRequest createCardRequest);
    CardResponse getCard(UUID id, UserDetails userDetails);
    CardResponse updateCardStatus(UUID cardId, CardStatus status, UserDetails userDetails);
}
