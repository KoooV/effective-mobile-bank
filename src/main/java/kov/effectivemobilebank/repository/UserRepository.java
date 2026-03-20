package kov.effectivemobilebank.repository;

import java.util.Optional;
import java.util.UUID;
import kov.effectivemobilebank.model.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, UUID> {

    Optional<User> findByUsername(String username);

    Optional<User> findByEmail(String email);
}
