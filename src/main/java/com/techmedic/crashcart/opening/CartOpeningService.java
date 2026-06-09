package com.techmedic.crashcart.opening;

import com.techmedic.crashcart.cart.Cart;
import com.techmedic.crashcart.cart.CartRepository;
import com.techmedic.crashcart.cart.CartStatus;
import com.techmedic.crashcart.cart.ProtocolItem;
import com.techmedic.crashcart.item.ItemCatalog;
import com.techmedic.crashcart.item.ItemCatalogRepository;
import com.techmedic.crashcart.item.ItemLot;
import com.techmedic.crashcart.item.ItemLotRepository;
import com.techmedic.crashcart.notification.NotificationService;
import com.techmedic.crashcart.notification.dto.CartStatusNotification;
import com.techmedic.crashcart.notification.dto.ScanLineNotification;
import com.techmedic.crashcart.opening.dto.*;
import com.techmedic.crashcart.user.AppUser;
import com.techmedic.crashcart.user.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CartOpeningService {

    private final CartOpeningRepository openingRepository;
    private final CartOpeningLineRepository lineRepository;
    private final CartRepository cartRepository;
    private final ItemLotRepository lotRepository;
    private final ItemCatalogRepository catalogRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    // ── Iniciar apertura ──────────────────────────────────────────────────────

    @Transactional
    public CartOpeningResponse startOpening(CartOpeningRequest request) {
        Cart cart = cartRepository.findById(request.getCartId())
                .orElseThrow(() -> new EntityNotFoundException("Carro no encontrado: " + request.getCartId()));

        // Verificar que no haya ya una apertura en progreso para este carro
        openingRepository.findByCartIdAndStatus(cart.getId(), OpeningStatus.IN_PROGRESS)
                .ifPresent(o -> { throw new IllegalStateException("El carro ya tiene una apertura en progreso"); });

        CartOpening opening = CartOpening.builder()
                .cart(cart)
                .openingDate(request.getOpeningDate())
                .openingReason(request.getOpeningReason())
                .otherReasonDetail(request.getOtherReasonDetail())
                .openingLockNumber(request.getOpeningLockNumber())
                .witnessedByName(request.getWitnessedByName())
                .witnessedByPosition(request.getWitnessedByPosition())
                .build();

        if (request.getVerifiedById() != null) {
            AppUser verifier = userRepository.findById(request.getVerifiedById())
                    .orElseThrow(() -> new EntityNotFoundException("Usuario no encontrado: " + request.getVerifiedById()));
            opening.setVerifiedBy(verifier);
        }

        cart.setStatus(CartStatus.OPEN);
        cart.setLastOpeningAt(LocalDateTime.now());
        cartRepository.save(cart);

        CartOpening saved = openingRepository.save(opening);

        notificationService.notifyCartStatus(CartStatusNotification.builder()
                .cartId(cart.getId())
                .cartName(cart.getName())
                .cartLocation(cart.getLocation())
                .status(CartStatus.OPEN)
                .openingId(saved.getId())
                .timestamp(LocalDateTime.now())
                .build());

        return toResponse(saved);
    }

    // ── Escanear ítem con código de barras ────────────────────────────────────

    @Transactional
    public CartOpeningLineResponse scanItem(Long openingId, ScanRequest request) {
        CartOpening opening = getOpeningInProgress(openingId);

        ItemLot lot = lotRepository.findByInternalBarcode(request.getBarcode())
                .orElseThrow(() -> new EntityNotFoundException(
                        "Código de barras no reconocido: " + request.getBarcode()));

        // Si ya existe una línea para este lote, solo incrementamos la cantidad
        CartOpeningLine line = lineRepository.findByOpeningId(openingId)
                .stream()
                .filter(l -> lot.equals(l.getItemLot()))
                .findFirst()
                .orElse(null);

        if (line != null) {
            line.setQuantityFound(line.getQuantityFound() + 1);
        } else {
            line = CartOpeningLine.builder()
                    .opening(opening)
                    .itemCatalog(lot.getItemCatalog())
                    .itemLot(lot)
                    .quantityFound(1)
                    .present(true)
                    .build();
        }

        CartOpeningLine savedLine = lineRepository.save(line);

        notificationService.notifyScanLine(openingId, ScanLineNotification.builder()
                .openingId(openingId)
                .itemName(lot.getItemCatalog().getName())
                .itemCategory(lot.getItemCatalog().getCategory().getDisplayName())
                .barcode(lot.getInternalBarcode())
                .lotNumber(lot.getLotNumber())
                .expirationDate(lot.getExpirationDate())
                .quantityFound(savedLine.getQuantityFound())
                .timestamp(LocalDateTime.now())
                .build());

        return toLineResponse(savedLine);
    }

    // ── Agregar línea manual (equipos, ítems sin barcode) ─────────────────────

    @Transactional
    public CartOpeningLineResponse addManualLine(Long openingId, ManualLineRequest request) {
        CartOpening opening = getOpeningInProgress(openingId);

        ItemCatalog item = catalogRepository.findById(request.getItemCatalogId())
                .orElseThrow(() -> new EntityNotFoundException("Ítem no encontrado: " + request.getItemCatalogId()));

        CartOpeningLine line = CartOpeningLine.builder()
                .opening(opening)
                .itemCatalog(item)
                .lotNumberManual(request.getLotNumber())
                .expirationDateManual(request.getExpirationDate())
                .maintenanceDate(request.getMaintenanceDate())
                .quantityFound(request.getQuantity())
                .present(request.isPresent())
                .observations(request.getObservations())
                .build();

        CartOpeningLine savedLine = lineRepository.save(line);

        notificationService.notifyScanLine(openingId, ScanLineNotification.builder()
                .openingId(openingId)
                .itemName(item.getName())
                .itemCategory(item.getCategory().getDisplayName())
                .barcode(null)
                .lotNumber(request.getLotNumber())
                .expirationDate(request.getExpirationDate())
                .quantityFound(savedLine.getQuantityFound())
                .timestamp(LocalDateTime.now())
                .build());

        return toLineResponse(savedLine);
    }

    // ── Completar apertura ────────────────────────────────────────────────────

    @Transactional
    public CartOpeningResponse completeOpening(Long openingId, CompleteOpeningRequest request) {
        CartOpening opening = getOpeningInProgress(openingId);

        opening.setClosingLockNumber(request.getClosingLockNumber());
        opening.setNotes(request.getNotes());
        opening.setStatus(OpeningStatus.COMPLETED);
        opening.setCompletedAt(LocalDateTime.now());

        // Actualizar el candado actual del carro y volver a sellarlo
        Cart cart = opening.getCart();
        cart.setCurrentSealNumber(request.getClosingLockNumber());
        cart.setStatus(CartStatus.SEALED);
        cartRepository.save(cart);

        CartOpening completed = openingRepository.save(opening);

        notificationService.notifyCartStatus(CartStatusNotification.builder()
                .cartId(cart.getId())
                .cartName(cart.getName())
                .cartLocation(cart.getLocation())
                .status(CartStatus.SEALED)
                .openingId(completed.getId())
                .timestamp(LocalDateTime.now())
                .build());

        return toResponse(completed);
    }

    // ── Consultas ─────────────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public CartOpeningResponse findById(Long openingId) {
        CartOpening opening = openingRepository.findById(openingId)
                .orElseThrow(() -> new EntityNotFoundException("Apertura no encontrada: " + openingId));
        return toResponse(opening);
    }

    @Transactional(readOnly = true)
    public List<CartOpeningResponse> findByCart(Long cartId) {
        return openingRepository.findByCartIdOrderByOpeningDateDesc(cartId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // ── Utilidades privadas ───────────────────────────────────────────────────

    private CartOpening getOpeningInProgress(Long openingId) {
        CartOpening opening = openingRepository.findById(openingId)
                .orElseThrow(() -> new EntityNotFoundException("Apertura no encontrada: " + openingId));
        if (opening.getStatus() != OpeningStatus.IN_PROGRESS) {
            throw new IllegalStateException("La apertura ya está completada");
        }
        return opening;
    }

    private CartOpeningResponse toResponse(CartOpening opening) {
        List<CartOpeningLine> lines = lineRepository.findByOpeningId(opening.getId());
        List<CartOpeningLineResponse> lineResponses = lines.stream()
                .map(this::toLineResponse)
                .toList();

        // Calcular cumplimiento vs protocolo
        int totalRequired = 0;
        int totalFound = 0;

        Cart cart = opening.getCart();
        if (cart.getProtocol() != null) {
            // Agrupar cantidades encontradas por ítem
            Map<Long, Integer> foundByItem = lines.stream()
                    .filter(CartOpeningLine::isPresent)
                    .collect(Collectors.groupingBy(
                            l -> l.getItemCatalog().getId(),
                            Collectors.summingInt(CartOpeningLine::getQuantityFound)));

            for (ProtocolItem required : cart.getProtocol().getItems()) {
                int req = required.getRequiredQuantity();
                int found = foundByItem.getOrDefault(required.getItemCatalog().getId(), 0);
                totalRequired += req;
                totalFound += Math.min(found, req); // no contar el exceso
            }
        }

        int totalMissing = totalRequired - totalFound;
        boolean compliant = totalRequired > 0 && totalMissing == 0;

        return CartOpeningResponse.builder()
                .id(opening.getId())
                .cartId(cart.getId())
                .cartName(cart.getName())
                .cartLocation(cart.getLocation())
                .openingDate(opening.getOpeningDate())
                .openingReason(opening.getOpeningReason())
                .openingReasonDisplayName(opening.getOpeningReason().getDisplayName())
                .openingLockNumber(opening.getOpeningLockNumber())
                .closingLockNumber(opening.getClosingLockNumber())
                .verifiedByName(opening.getVerifiedBy() != null ? opening.getVerifiedBy().getFullName() : null)
                .witnessedByName(opening.getWitnessedByName())
                .witnessedByPosition(opening.getWitnessedByPosition())
                .status(opening.getStatus())
                .notes(opening.getNotes())
                .lines(lineResponses)
                .totalRequired(totalRequired)
                .totalFound(totalFound)
                .totalMissing(totalMissing)
                .compliant(compliant)
                .build();
    }

    private CartOpeningLineResponse toLineResponse(CartOpeningLine line) {
        ItemLot lot = line.getItemLot();
        LocalDate expDate = lot != null ? lot.getExpirationDate() : line.getExpirationDateManual();
        String lotNumber = lot != null ? lot.getLotNumber() : line.getLotNumberManual();
        String barcode = lot != null ? lot.getInternalBarcode() : null;

        boolean expiringSoon = expDate != null && expDate.isBefore(LocalDate.now().plusDays(90));

        return CartOpeningLineResponse.builder()
                .id(line.getId())
                .itemCatalogId(line.getItemCatalog().getId())
                .itemName(line.getItemCatalog().getName())
                .itemCategory(line.getItemCatalog().getCategory().getDisplayName())
                .lotNumber(lotNumber)
                .expirationDate(expDate)
                .internalBarcode(barcode)
                .quantityFound(line.getQuantityFound())
                .present(line.isPresent())
                .expiringSoon(expiringSoon)
                .maintenanceDate(line.getMaintenanceDate())
                .observations(line.getObservations())
                .build();
    }
}
