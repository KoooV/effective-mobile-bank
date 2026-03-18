package kov.effectivemobilebank.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import java.util.UUID;

@RestController("/api/v1/admin/users")
public class AdminUserController {
    @PatchMapping("/{id}/block")
    public ResponseEntity<?> blockUser(@RequestBody UUID id){return null;}

    @PatchMapping("{id}/unblockUser")
    public ResponseEntity<?> unblockUser(@RequestBody UUID id){return null;}
}
