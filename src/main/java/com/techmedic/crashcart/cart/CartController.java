package com.techmedic.crashcart.cart;

import com.techmedic.crashcart.cart.dto.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    // ── Protocolos ────────────────────────────────────────────────────────────

    @PostMapping("/api/protocols")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<CartProtocolResponse> createProtocol(
            @Valid @RequestBody CartProtocolRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(cartService.createProtocol(request));
    }

    @GetMapping("/api/protocols")
    public ResponseEntity<List<CartProtocolResponse>> getAllProtocols() {
        return ResponseEntity.ok(cartService.findAllProtocols());
    }

    @PostMapping("/api/protocols/{id}/items")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<CartProtocolResponse> addItemToProtocol(
            @PathVariable Long id,
            @Valid @RequestBody ProtocolItemRequest request) {
        return ResponseEntity.ok(cartService.addItemToProtocol(id, request));
    }

    // ── Carros ────────────────────────────────────────────────────────────────

    @PostMapping("/api/carts")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<CartResponse> createCart(
            @Valid @RequestBody CartRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(cartService.createCart(request));
    }

    @GetMapping("/api/carts")
    public ResponseEntity<List<CartResponse>> getAllCarts() {
        return ResponseEntity.ok(cartService.findAllCarts());
    }

    @GetMapping("/api/carts/{id}")
    public ResponseEntity<CartResponse> getCart(@PathVariable Long id) {
        return ResponseEntity.ok(cartService.findCartById(id));
    }

    // PATCH se usa cuando solo se actualiza un campo, no el objeto completo
    @PatchMapping("/api/carts/{id}/seal")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<CartResponse> updateSeal(
            @PathVariable Long id,
            @RequestParam String sealNumber) {
        return ResponseEntity.ok(cartService.updateSealNumber(id, sealNumber));
    }
}
