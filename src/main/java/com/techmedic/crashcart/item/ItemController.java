package com.techmedic.crashcart.item;

import com.techmedic.crashcart.item.dto.ItemCatalogRequest;
import com.techmedic.crashcart.item.dto.ItemCatalogResponse;
import com.techmedic.crashcart.item.dto.ItemLotRequest;
import com.techmedic.crashcart.item.dto.ItemLotResponse;
import com.techmedic.crashcart.shared.BarcodeService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/items")
@RequiredArgsConstructor
public class ItemController {

    private final ItemService itemService;
    private final BarcodeService barcodeService;

    // ── Catálogo ──────────────────────────────────────────────────────────────

    @GetMapping
    public ResponseEntity<List<ItemCatalogResponse>> getItems(
            @RequestParam(required = false) ItemCategory category,
            @RequestParam(required = false) String search) {

        List<ItemCatalogResponse> result;

        if (category != null) {
            result = itemService.findByCategory(category);
        } else if (search != null && !search.isBlank()) {
            result = itemService.searchByName(search);
        } else {
            result = itemService.findAllItems();
        }

        return ResponseEntity.ok(result);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<ItemCatalogResponse> createItem(
            @Valid @RequestBody ItemCatalogRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(itemService.createItem(request));
    }

    // ── Lotes ─────────────────────────────────────────────────────────────────

    @PostMapping("/lots")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<ItemLotResponse> registerLot(
            @Valid @RequestBody ItemLotRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(itemService.registerLot(request));
    }

    @GetMapping("/lots/barcode/{barcode}")
    public ResponseEntity<ItemLotResponse> findByBarcode(
            @PathVariable String barcode) {
        return ResponseEntity.ok(itemService.findByBarcode(barcode));
    }

    @GetMapping("/{id}/lots")
    public ResponseEntity<List<ItemLotResponse>> getLotsByItem(
            @PathVariable Long id) {
        return ResponseEntity.ok(itemService.findLotsByItem(id));
    }

    // Devuelve la imagen PNG de la etiqueta lista para imprimir
    @GetMapping(value = "/lots/{id}/label", produces = MediaType.IMAGE_PNG_VALUE)
    public ResponseEntity<byte[]> getLotLabel(@PathVariable Long id) {
        ItemLot lot = itemService.findLotEntityById(id);
        byte[] image = barcodeService.generateLotLabel(
                lot.getInternalBarcode(),
                lot.getItemCatalog().getName(),
                lot.getLotNumber(),
                lot.getExpirationDate()
        );
        return ResponseEntity.ok(image);
    }

    @GetMapping(value = "/lots/{id}/qr", produces = MediaType.IMAGE_PNG_VALUE)
    public ResponseEntity<byte[]> getLotQr(@PathVariable Long id) {
        ItemLot lot = itemService.findLotEntityById(id);
        return ResponseEntity.ok(barcodeService.generateQrBytes(lot.getInternalBarcode()));
    }
}
