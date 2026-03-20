package kov.effectivemobilebank.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import kov.effectivemobilebank.dto.response.CardResponse;
import kov.effectivemobilebank.model.enums.CardStatus;
import kov.effectivemobilebank.service.CardService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/my/cards")
@RequiredArgsConstructor
@Tag(name = "Client Cards", description = "Endpoints for managing user's own cards")
public class ClientCardController {
    
    private final CardService cardService;

    // Поиск + пагинация своих карт
    @GetMapping
    @Operation(summary = "Get my cards", description = "Retrieve a paginated list of the current user's cards")
    public ResponseEntity<Page<CardResponse>> getMyCards(
            Pageable pageable, 
            @RequestParam(required = false) CardStatus status,
            @AuthenticationPrincipal UserDetails userDetails
    ) { 
        return ResponseEntity.ok(cardService.getAllCards(pageable, status, userDetails));
    }

    // Детальная инфа (включая баланс)
    @GetMapping("/{id}")
    @Operation(summary = "Get card details", description = "Retrieve detailed information about a specific card")
    public ResponseEntity<CardResponse> getMyCardDetails(@PathVariable UUID id, @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(cardService.getCard(id, userDetails));
    }

    // Запрос на блокировку
    @PostMapping("/{id}/block-request")
    @Operation(summary = "Block card", description = "Block the user's card. Users can only block their own cards.")
    public ResponseEntity<CardResponse> requestCardBlock(@PathVariable UUID id, @AuthenticationPrincipal UserDetails userDetails) {
        CardResponse response = cardService.updateCardStatus(id, CardStatus.BLOCKED, userDetails);
        return ResponseEntity.ok(response);
    }
}
