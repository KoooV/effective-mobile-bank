package kov.effectivemobilebank.repository;

import java.util.Optional;
import kov.effectivemobilebank.model.entity.Card;
import kov.effectivemobilebank.model.enums.CardStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface CardRepository extends JpaRepository<Card, Long>, JpaSpecificationExecutor<Card> {

    Page<Card> findAllByUserId(Long userId, Pageable pageable);

    Optional<Card> findByMaskedNumber(String maskedNumber);

    Page<Card> findAllByStatusAndUserId(CardStatus status, Long userId, Pageable pageable);
}

