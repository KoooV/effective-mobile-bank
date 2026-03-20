package kov.effectivemobilebank.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import kov.effectivemobilebank.dto.response.UserResponse;
import kov.effectivemobilebank.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@PreAuthorize("hasRole('ADMIN')") // Только администраторы могут блокировать/разблокировать пользователей
@RestController
@RequestMapping("/api/v1/admin/users")
@RequiredArgsConstructor
@Tag(name = "Admin Users", description = "Administrative endpoints for managing users")
public class AdminUserController {
    
    private final UserService userService;

    @GetMapping
    @Operation(summary = "Get all users", description = "Retrieve a paginated list of all users")
    public ResponseEntity<Page<UserResponse>> getAllUsers(Pageable pageable) {
        return ResponseEntity.ok(userService.getAllUsers(pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get user details", description = "Retrieve detailed information about a specific user")
    public ResponseEntity<UserResponse> getUser(@PathVariable UUID id) {
        return ResponseEntity.ok(userService.getUser(id));
    }

    @PatchMapping("/{id}/block")
    @Operation(summary = "Block user", description = "Block a user to prevent login and operations")
    public ResponseEntity<Void> blockUser(@PathVariable UUID id){
        userService.blockUser(id);
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/{id}/unblock")
    @Operation(summary = "Unblock user", description = "Restore access for a blocked user")
    public ResponseEntity<Void> unblockUser(@PathVariable UUID id){
        userService.unblockUser(id);
        return ResponseEntity.ok().build();
    }
}
