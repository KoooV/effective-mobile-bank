package kov.effectivemobilebank.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController("/api/v1/my/cards")
public class ClientCardController {
    // Поиск + пагинация своих карт
    @GetMapping
    public ResponseEntity<?> getMyCards() { return null; }

    // Детальная инфа (включая баланс)
    @GetMapping("/{id}")
    public ResponseEntity<?> getMyCardDetails(@PathVariable Long id) { return null; }

    // Запрос на блокировку
    @PostMapping("/{id}/block-request")
    public ResponseEntity<?> requestCardBlock(@PathVariable Long id) { return null; }
}
