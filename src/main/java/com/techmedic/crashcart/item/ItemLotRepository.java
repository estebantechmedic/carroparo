package com.techmedic.crashcart.item;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ItemLotRepository extends JpaRepository<ItemLot, Long> {

    Optional<ItemLot> findByInternalBarcode(String internalBarcode);

    Optional<ItemLot> findByItemCatalogIdAndLotNumber(Long itemCatalogId, String lotNumber);

    List<ItemLot> findByItemCatalogId(Long itemCatalogId);

    // Lotes con vencimiento antes de una fecha dada
    @Query("SELECT l FROM ItemLot l WHERE l.expirationDate <= :date ORDER BY l.expirationDate ASC")
    List<ItemLot> findExpiringBefore(LocalDate date);
}
