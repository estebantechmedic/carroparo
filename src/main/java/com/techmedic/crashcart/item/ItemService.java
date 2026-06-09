package com.techmedic.crashcart.item;

import com.techmedic.crashcart.item.dto.ItemCatalogRequest;
import com.techmedic.crashcart.item.dto.ItemCatalogResponse;
import com.techmedic.crashcart.item.dto.ItemLotRequest;
import com.techmedic.crashcart.item.dto.ItemLotResponse;
import com.techmedic.crashcart.settings.AppSettingService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@SuppressWarnings("null") // falsos positivos del análisis estático de Eclipse con Lombok/JPA
public class ItemService {

    private final ItemCatalogRepository catalogRepository;
    private final ItemLotRepository lotRepository;
    private final AppSettingService settingService;

    // ── Catálogo ──────────────────────────────────────────────────────────────

    @Transactional
    public ItemCatalogResponse createItem(ItemCatalogRequest request) {
        ItemCatalog item = ItemCatalog.builder()
                .name(request.getName())
                .category(request.getCategory())
                .invimaRegistry(request.getInvimaRegistry())
                .inventoryCode(request.getInventoryCode())
                .requiresLot(request.isRequiresLot())
                .build();
        return toResponse(catalogRepository.save(item));
    }

    @Transactional(readOnly = true)
    public List<ItemCatalogResponse> findAllItems() {
        return catalogRepository.findByActiveTrue()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ItemCatalogResponse> findByCategory(ItemCategory category) {
        return catalogRepository.findByCategoryAndActiveTrue(category)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ItemCatalogResponse> searchByName(String name) {
        return catalogRepository.findByNameContainingIgnoreCaseAndActiveTrue(name)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // ── Lotes ─────────────────────────────────────────────────────────────────

    @Transactional
    public ItemLotResponse registerLot(ItemLotRequest request) {
        ItemCatalog item = catalogRepository.findById(request.getItemCatalogId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "Ítem no encontrado: " + request.getItemCatalogId()));

        ItemLot lot = ItemLot.builder()
                .itemCatalog(item)
                .lotNumber(request.getLotNumber())
                .expirationDate(request.getExpirationDate())
                .build();

        // Guardamos primero para obtener el ID generado por la base de datos
        lot = lotRepository.save(lot);

        // Con el ID ya asignado, generamos el código interno: CP-00001234
        lot.setInternalBarcode(generateBarcode(lot.getId()));
        lot = lotRepository.save(lot);

        return toResponse(lot);
    }

    @Transactional(readOnly = true)
    public ItemLotResponse findByBarcode(String barcode) {
        ItemLot lot = lotRepository.findByInternalBarcode(barcode)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Código de barras no encontrado: " + barcode));
        return toResponse(lot);
    }

    @Transactional(readOnly = true)
    public ItemLot findLotEntityById(Long id) {
        return lotRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Lote no encontrado: " + id));
    }

    @Transactional(readOnly = true)
    public List<ItemLotResponse> findLotsByItem(Long itemCatalogId) {
        return lotRepository.findByItemCatalogId(itemCatalogId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // ── Utilidades privadas ───────────────────────────────────────────────────

    private String generateBarcode(Long id) {
        return String.format("CP-%08d", id);
    }

    private ItemCatalogResponse toResponse(ItemCatalog item) {
        return ItemCatalogResponse.builder()
                .id(item.getId())
                .name(item.getName())
                .category(item.getCategory())
                .categoryDisplayName(item.getCategory().getDisplayName())
                .invimaRegistry(item.getInvimaRegistry())
                .inventoryCode(item.getInventoryCode())
                .requiresLot(item.isRequiresLot())
                .build();
    }

    private ItemLotResponse toResponse(ItemLot lot) {
        int alertDays = settingService.getDaysBeforeExpiryAlert();
        boolean expiringSoon = lot.getExpirationDate()
                .isBefore(LocalDate.now().plusDays(alertDays));
        return ItemLotResponse.builder()
                .id(lot.getId())
                .itemCatalogId(lot.getItemCatalog().getId())
                .itemName(lot.getItemCatalog().getName())
                .lotNumber(lot.getLotNumber())
                .expirationDate(lot.getExpirationDate())
                .internalBarcode(lot.getInternalBarcode())
                .expiringSoon(expiringSoon)
                .build();
    }
}
