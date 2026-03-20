package kov.effectivemobilebank.service;

import kov.effectivemobilebank.dto.response.UserResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.UUID;

public interface UserService {

    void blockUser(UUID id);

    void unblockUser(UUID id);

    UserResponse getUser(UUID id);

    Page<UserResponse> getAllUsers(Pageable pageable);
}
