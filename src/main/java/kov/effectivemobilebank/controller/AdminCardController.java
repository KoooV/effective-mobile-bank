package kov.effectivemobilebank.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import kov.effectivemobilebank.dto.request.CreateCardRequest;
import kov.effectivemobilebank.dto.request.UpdateCardStatusRequest;
import kov.effectivemobilebank.dto.response.CardResponse;
import kov.effectivemobilebank.model.enums.CardStatus;
import kov.effectivemobilebank.service.CardService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@PreAuthorize("hasRole('ADMIN')") // Только администраторы могут управлять картами
@RestController
@RequestMapping("/api/v1/admin/cards")
@RequiredArgsConstructor
@Tag(name = "Admin Cards", description = "Administrative endpoints for managing all cards")
public class AdminCardController {

    private final CardService cardService;

    // Получение всех карт (с пагинацией и опциональным фильтром по userId)
    @GetMapping
    @Operation(summary = "Get all cards", description = "Retrieve a paginated list of all cards in the system. Can filter by status.")
    public ResponseEntity<Page<CardResponse>> getAllCards(
            Pageable pageable,
            @RequestParam(required = false) CardStatus status,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        return ResponseEntity.ok(cardService.getAllCards(pageable, status, userDetails));
    }

    @PostMapping
    @Operation(summary = "Create card", description = "Issue a new card for a specific user.")
    public ResponseEntity<CardResponse> createCard(@Valid @RequestBody CreateCardRequest request) {
        return ResponseEntity.ok(cardService.createCard(request));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Update card status", description = "Change the status of any card (e.g. activate, block).")
    public ResponseEntity<CardResponse> updateCardStatus(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateCardStatusRequest request,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        return ResponseEntity.ok(cardService.updateCardStatus(id, request.status(), userDetails));
    }
}
