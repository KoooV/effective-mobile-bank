package kov.effectivemobilebank.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.UUID;

@PreAuthorize("hasRole('ADMIN')") // Только администраторы могут блокировать/разблокировать пользователей
@RestController
@RequestMapping("/api/v1/admin/users")
public class AdminUserController {
    @PatchMapping("/{id}/block")
    public ResponseEntity<Void> blockUser(@PathVariable UUID id){return null;}

    @PatchMapping("/{id}/unblock")
    public ResponseEntity<Void> unblockUser(@PathVariable UUID id){return null;}
}
