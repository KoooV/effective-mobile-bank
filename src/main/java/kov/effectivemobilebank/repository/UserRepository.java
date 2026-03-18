package kov.effectivemobilebank.repository;

import java.util.Optional;
import kov.effectivemobilebank.model.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);
}

