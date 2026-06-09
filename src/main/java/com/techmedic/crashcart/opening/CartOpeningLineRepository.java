package com.techmedic.crashcart.opening;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CartOpeningLineRepository extends JpaRepository<CartOpeningLine, Long> {

    List<CartOpeningLine> findByOpeningId(Long openingId);

    List<CartOpeningLine> findByItemLotId(Long itemLotId);

    List<CartOpeningLine> findByItemCatalogId(Long itemCatalogId);
}
