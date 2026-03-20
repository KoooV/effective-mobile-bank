package kov.effectivemobilebank.service.impl;

import kov.effectivemobilebank.exception.UserNotFoundException;
import kov.effectivemobilebank.model.entity.CustomUserDetails;
import kov.effectivemobilebank.model.entity.User;
import kov.effectivemobilebank.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;
import java.util.UUID;

@RequiredArgsConstructor
@Component
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + email));
        return new CustomUserDetails(user);
    }

    /**
     * Загрузка пользователя по id.
     * Используется JWT-фильтром, потому что в access token subject = userId.
     */
    public UserDetails loadUserById(UUID userId) throws UsernameNotFoundException {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("Пользователь не найден"));
        return new CustomUserDetails(user);
    }
}
