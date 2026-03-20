package kov.effectivemobilebank.controller;

import kov.effectivemobilebank.dto.response.CardResponse;
import kov.effectivemobilebank.service.CardService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/my/cards")
@RequiredArgsConstructor
public class ClientCardController {
    
    private final CardService cardService;

    // Поиск + пагинация своих карт
    @GetMapping
    public ResponseEntity<Page<CardResponse>> getMyCards(Pageable pageable, @AuthenticationPrincipal UserDetails userDetails) { return null; }

    // Детальная инфа (включая баланс)
    @GetMapping("/{id}")
    public ResponseEntity<CardResponse> getMyCardDetails(@PathVariable UUID id, @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(cardService.getCard(id, userDetails));
    }

    // Запрос на блокировку
    @PostMapping("/{id}/block-request")
    public ResponseEntity<Void> requestCardBlock(@PathVariable UUID id, @AuthenticationPrincipal UserDetails userDetails) { return null; }
}
