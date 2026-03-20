package kov.effectivemobilebank.controller;

import jakarta.validation.Valid;
import kov.effectivemobilebank.dto.request.CreateCardRequest;
import kov.effectivemobilebank.dto.request.UpdateCardStatusRequest;
import kov.effectivemobilebank.dto.response.CardResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@PreAuthorize("hasRole('ADMIN')") // Только администраторы могут управлять картами
@RestController
@RequestMapping("/api/v1/admin/cards")
public class AdminCardController {
    // Получение всех карт (с пагинацией и опциональным фильтром по userId)
    @GetMapping
    public ResponseEntity<Page<CardResponse>> getAllCards(Pageable pageable) { return null; }

    @PostMapping
    public ResponseEntity<CardResponse> createCard(@Valid @RequestBody CreateCardRequest request) { return null; }

    @PatchMapping("/{id}/status")
    public ResponseEntity<CardResponse> updateCardStatus(@PathVariable UUID id, @Valid @RequestBody UpdateCardStatusRequest request) { return null; }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCard(@PathVariable UUID id) { return null; }

}
