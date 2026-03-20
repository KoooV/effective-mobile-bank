package kov.effectivemobilebank.repository;

import java.util.Optional;
import java.util.UUID;
import kov.effectivemobilebank.model.entity.Card;
import kov.effectivemobilebank.model.enums.CardStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface CardRepository extends JpaRepository<Card, UUID>, JpaSpecificationExecutor<Card> {

    Page<Card> findAllByUserId(UUID userId, Pageable pageable);

    Optional<Card> findByMaskedNumber(String maskedNumber);

    Page<Card> findAllByStatus(CardStatus status, Pageable pageable);

    Page<Card> findAllByStatusAndUserId(CardStatus status, UUID userId, Pageable pageable);
}
