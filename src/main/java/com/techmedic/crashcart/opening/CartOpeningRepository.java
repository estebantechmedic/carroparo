package com.techmedic.crashcart.opening;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface CartOpeningRepository extends JpaRepository<CartOpening, Long> {

    List<CartOpening> findByCartIdOrderByOpeningDateDesc(Long cartId);

    List<CartOpening> findByOpeningDateBetweenOrderByOpeningDateDesc(LocalDate from, LocalDate to);

    Optional<CartOpening> findByCartIdAndStatus(Long cartId, OpeningStatus status);

    List<CartOpening> findByOpeningReasonOrderByOpeningDateDesc(OpeningReason reason);

    long countByStatus(OpeningStatus status);

    // Las 5 aperturas más recientes, sin importar carro ni estado
    List<CartOpening> findTop5ByOrderByCreatedAtDesc();
}
