package kov.effectivemobilebank.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController("/api/v1/transactions")
public class TransactionController {

    @PostMapping("/transfer")
    public ResponseEntity<?> transfer(){
        return null;
    }
}
