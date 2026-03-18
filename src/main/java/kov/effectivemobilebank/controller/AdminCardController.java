package kov.effectivemobilebank.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController("/api/v1/admin/cards")
public class AdminCardController {
    // Получение всех карт (с пагинацией и опциональным фильтром по userId)
    @GetMapping
    public ResponseEntity<?> getAllCards() { return null; }

    @PostMapping
    public ResponseEntity<?> createCard() { return null; }

    @PatchMapping("/{id}/block")
    public ResponseEntity<?> blockCard(@PathVariable UUID id) { return null; }

    @PatchMapping("/{id}/activate")
    public ResponseEntity<?> activateCard(@PathVariable UUID id) { return null; }

    // Добавлено удаление (из ТЗ)
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteCard(@PathVariable UUID id) { return null; }

}
