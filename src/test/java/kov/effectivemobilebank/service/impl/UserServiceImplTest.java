package kov.effectivemobilebank.service.impl;

import kov.effectivemobilebank.dto.response.UserResponse;
import kov.effectivemobilebank.exception.UserNotFoundException;
import kov.effectivemobilebank.model.entity.User;
import kov.effectivemobilebank.model.enums.Role;
import kov.effectivemobilebank.model.enums.UserStatus;
import kov.effectivemobilebank.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserServiceImpl userService;

    private User testUser;
    private final UUID userId = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(userId)
                .username("testuser")
                .email("test@example.com")
                .role(Role.USER)
                .status(UserStatus.ACTIVE)
                .build();
    }

    @Test
    @DisplayName("Block user successfully")
    void blockUser_ShouldUpdateStatusToBlocked() {
        when(userRepository.findById(userId)).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        userService.blockUser(userId);

        assertEquals(UserStatus.BLOCKED, testUser.getStatus());
        verify(userRepository).save(testUser);
    }

    @Test
    @DisplayName("Unblock user successfully")
    void unblockUser_ShouldUpdateStatusToActive() {
        testUser.setStatus(UserStatus.BLOCKED);
        when(userRepository.findById(userId)).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        userService.unblockUser(userId);

        assertEquals(UserStatus.ACTIVE, testUser.getStatus());
        verify(userRepository).save(testUser);
    }

    @Test
    @DisplayName("Get user by ID - Success")
    void getUser_ShouldReturnUserResponse() {
        when(userRepository.findById(userId)).thenReturn(Optional.of(testUser));

        UserResponse response = userService.getUser(userId);

        assertNotNull(response);
        assertEquals(userId, response.id());
        assertEquals("testuser", response.username());
    }

    @Test
    @DisplayName("Get user by ID - Not Found")
    void getUser_ShouldThrowException_WhenUserNotFound() {
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> userService.getUser(userId));
    }

    @Test
    @DisplayName("Get all users - Success")
    void getAllUsers_ShouldReturnPageOfUserResponses() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<User> userPage = new PageImpl<>(List.of(testUser));
        when(userRepository.findAll(pageable)).thenReturn(userPage);

        Page<UserResponse> result = userService.getAllUsers(pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals("testuser", result.getContent().get(0).username());
    }
}

