package com.techmedic.crashcart.item;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ItemCatalogRepository extends JpaRepository<ItemCatalog, Long> {

    List<ItemCatalog> findByCategoryAndActiveTrue(ItemCategory category);

    List<ItemCatalog> findByActiveTrue();

    List<ItemCatalog> findByNameContainingIgnoreCaseAndActiveTrue(String name);

    long countByActiveTrue();
}
