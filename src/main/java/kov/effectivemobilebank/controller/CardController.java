package kov.effectivemobilebank.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import kov.effectivemobilebank.dto.CardResponseDTO;
import kov.effectivemobilebank.dto.CreateCardRequest;
import kov.effectivemobilebank.model.enums.CardStatus;
import kov.effectivemobilebank.service.CardService;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/cards")
@RequiredArgsConstructor
@Tag(name = "Cards", description = "Endpoints for managing bank cards")
public class CardController {

    private final CardService cardService;

    @GetMapping
    @Operation(summary = "Get all cards", description = "Get cards with pagination and filtering. Users assume only their cards, Admins can see all.")
    public ResponseEntity<Page<CardResponseDTO>> getAllCards(
            @ParameterObject Pageable pageable,
            @RequestParam(required = false) CardStatus status,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(cardService.getAllCards(pageable, status, userDetails));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create a card", description = "Create a new card for a user (Admin only)")
    public ResponseEntity<CardResponseDTO> createCard(
            @Valid @RequestBody CreateCardRequest request) {
        return ResponseEntity.ok(cardService.createCard(request));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Update card status", description = "Block or activate a card.")
    public ResponseEntity<CardResponseDTO> updateCardStatus(
            @Parameter(description = "Card ID") @PathVariable Long id,
            @RequestParam CardStatus status,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(cardService.updateCardStatus(id, status, userDetails));
    }
}

