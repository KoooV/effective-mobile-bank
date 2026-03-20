package kov.effectivemobilebank.service.impl;

import kov.effectivemobilebank.dto.response.UserResponse;
import kov.effectivemobilebank.exception.UserNotFoundException;
import kov.effectivemobilebank.model.entity.User;
import kov.effectivemobilebank.model.enums.UserStatus;
import kov.effectivemobilebank.repository.UserRepository;
import kov.effectivemobilebank.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    @Override
    @Transactional
    public void blockUser(UUID id) {
        User user = getUserEntity(id);
        user.setStatus(UserStatus.BLOCKED);
        userRepository.save(user);
    }

    @Override
    @Transactional
    public void unblockUser(UUID id) {
        User user = getUserEntity(id);
        user.setStatus(UserStatus.ACTIVE);
        userRepository.save(user);
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getUser(UUID id) {
        return mapToResponse(getUserEntity(id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<UserResponse> getAllUsers(Pageable pageable) {
        return userRepository.findAll(pageable)
                .map(this::mapToResponse);
    }

    private User getUserEntity(UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + id));
    }

    private UserResponse mapToResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getRole(),
                user.getStatus()
        );
    }
}
