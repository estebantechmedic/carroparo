package com.techmedic.crashcart.cart;

import com.techmedic.crashcart.cart.dto.*;
import com.techmedic.crashcart.item.ItemCatalog;
import com.techmedic.crashcart.item.ItemCatalogRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CartService {

    private final CartRepository cartRepository;
    private final CartProtocolRepository protocolRepository;
    private final ItemCatalogRepository itemCatalogRepository;

    // ── Protocolos ────────────────────────────────────────────────────────────

    @Transactional
    public CartProtocolResponse createProtocol(CartProtocolRequest request) {
        CartProtocol protocol = CartProtocol.builder()
                .name(request.getName())
                .description(request.getDescription())
                .build();
        return toResponse(protocolRepository.save(protocol));
    }

    @Transactional(readOnly = true)
    public List<CartProtocolResponse> findAllProtocols() {
        return protocolRepository.findByActiveTrue()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public CartProtocolResponse addItemToProtocol(Long protocolId, ProtocolItemRequest request) {
        CartProtocol protocol = protocolRepository.findById(protocolId)
                .orElseThrow(() -> new EntityNotFoundException("Protocolo no encontrado: " + protocolId));

        ItemCatalog item = itemCatalogRepository.findById(request.getItemCatalogId())
                .orElseThrow(() -> new EntityNotFoundException("Ítem no encontrado: " + request.getItemCatalogId()));

        ProtocolItem protocolItem = ProtocolItem.builder()
                .protocol(protocol)
                .itemCatalog(item)
                .requiredQuantity(request.getRequiredQuantity())
                .notes(request.getNotes())
                .build();

        protocol.getItems().add(protocolItem);
        return toResponse(protocolRepository.save(protocol));
    }

    // ── Carros ────────────────────────────────────────────────────────────────

    @Transactional
    public CartResponse createCart(CartRequest request) {
        Cart cart = Cart.builder()
                .name(request.getName())
                .location(request.getLocation())
                .build();

        if (request.getProtocolId() != null) {
            CartProtocol protocol = protocolRepository.findById(request.getProtocolId())
                    .orElseThrow(() -> new EntityNotFoundException("Protocolo no encontrado: " + request.getProtocolId()));
            cart.setProtocol(protocol);
        }

        return toResponse(cartRepository.save(cart));
    }

    @Transactional(readOnly = true)
    public List<CartResponse> findAllCarts() {
        return cartRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public CartResponse findCartById(Long id) {
        return cartRepository.findById(id)
                .map(this::toResponse)
                .orElseThrow(() -> new EntityNotFoundException("Carro no encontrado: " + id));
    }

    @Transactional
    public CartResponse updateSealNumber(Long cartId, String sealNumber) {
        Cart cart = cartRepository.findById(cartId)
                .orElseThrow(() -> new EntityNotFoundException("Carro no encontrado: " + cartId));
        cart.setCurrentSealNumber(sealNumber);
        cart.setStatus(CartStatus.SEALED);
        return toResponse(cartRepository.save(cart));
    }

    // ── Conversiones privadas ─────────────────────────────────────────────────

    private CartProtocolResponse toResponse(CartProtocol protocol) {
        List<ProtocolItemResponse> items = protocol.getItems().stream()
                .map(pi -> ProtocolItemResponse.builder()
                        .id(pi.getId())
                        .itemCatalogId(pi.getItemCatalog().getId())
                        .itemName(pi.getItemCatalog().getName())
                        .itemCategory(pi.getItemCatalog().getCategory().getDisplayName())
                        .requiredQuantity(pi.getRequiredQuantity())
                        .notes(pi.getNotes())
                        .build())
                .toList();

        return CartProtocolResponse.builder()
                .id(protocol.getId())
                .name(protocol.getName())
                .description(protocol.getDescription())
                .active(protocol.isActive())
                .items(items)
                .build();
    }

    private CartResponse toResponse(Cart cart) {
        return CartResponse.builder()
                .id(cart.getId())
                .name(cart.getName())
                .location(cart.getLocation())
                .status(cart.getStatus())
                .statusDisplayName(cart.getStatus().getDisplayName())
                .currentSealNumber(cart.getCurrentSealNumber())
                .protocolId(cart.getProtocol() != null ? cart.getProtocol().getId() : null)
                .protocolName(cart.getProtocol() != null ? cart.getProtocol().getName() : null)
                .lastOpeningAt(cart.getLastOpeningAt())
                .build();
    }
}
