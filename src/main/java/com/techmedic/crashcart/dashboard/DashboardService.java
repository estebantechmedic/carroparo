package com.techmedic.crashcart.dashboard;

import com.techmedic.crashcart.cart.Cart;
import com.techmedic.crashcart.cart.CartRepository;
import com.techmedic.crashcart.cart.CartStatus;
import com.techmedic.crashcart.cart.ProtocolItem;
import com.techmedic.crashcart.item.ItemCatalogRepository;
import com.techmedic.crashcart.item.ItemLot;
import com.techmedic.crashcart.item.ItemLotRepository;
import com.techmedic.crashcart.opening.CartOpening;
import com.techmedic.crashcart.opening.CartOpeningLine;
import com.techmedic.crashcart.opening.CartOpeningLineRepository;
import com.techmedic.crashcart.opening.CartOpeningRepository;
import com.techmedic.crashcart.opening.OpeningStatus;
import com.techmedic.crashcart.settings.AppSettingService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@SuppressWarnings("null")
public class DashboardService {

    private final CartRepository            cartRepository;
    private final ItemCatalogRepository     catalogRepository;
    private final ItemLotRepository         lotRepository;
    private final CartOpeningRepository     openingRepository;
    private final CartOpeningLineRepository lineRepository;
    private final AppSettingService         settingService;

    @Transactional(readOnly = true)
    public DashboardResponse getDashboard() {
        return DashboardResponse.builder()
                .carts(buildCartStats())
                .lots(buildLotStats())
                .openings(buildOpeningStats())
                .catalog(buildCatalogStats())
                .build();
    }

    // ── Carros ────────────────────────────────────────────────────────────────

    private DashboardResponse.CartStats buildCartStats() {
        List<Cart> all = cartRepository.findAll();
        long sealed = all.stream().filter(c -> c.getStatus() == CartStatus.SEALED).count();
        return DashboardResponse.CartStats.builder()
                .total(all.size())
                .sealed(sealed)
                .open(all.size() - sealed)
                .build();
    }

    // ── Lotes ─────────────────────────────────────────────────────────────────

    private DashboardResponse.LotStats buildLotStats() {
        int alertDays = settingService.getDaysBeforeExpiryAlert();
        LocalDate today = LocalDate.now();
        LocalDate threshold = today.plusDays(alertDays);

        long totalLots = lotRepository.count();

        // findExpiringBefore devuelve lotes con expirationDate <= threshold
        List<ItemLot> withinThreshold = lotRepository.findExpiringBefore(threshold);
        long expired     = withinThreshold.stream()
                .filter(l -> l.getExpirationDate().isBefore(today))
                .count();
        long expiringSoon = withinThreshold.size() - expired;

        return DashboardResponse.LotStats.builder()
                .total(totalLots)
                .expired(expired)
                .expiringSoon(expiringSoon)
                .alertThresholdDays(alertDays)
                .build();
    }

    // ── Aperturas ─────────────────────────────────────────────────────────────

    private DashboardResponse.OpeningStats buildOpeningStats() {
        long total      = openingRepository.count();
        long completed  = openingRepository.countByStatus(OpeningStatus.COMPLETED);
        long inProgress = openingRepository.countByStatus(OpeningStatus.IN_PROGRESS);

        List<CartOpening> recent = openingRepository.findTop5ByOrderByCreatedAtDesc();
        List<DashboardResponse.RecentOpening> recentDtos = recent.stream()
                .map(this::toRecentOpening)
                .toList();

        return DashboardResponse.OpeningStats.builder()
                .total(total)
                .completed(completed)
                .inProgress(inProgress)
                .recent(recentDtos)
                .build();
    }

    private DashboardResponse.RecentOpening toRecentOpening(CartOpening opening) {
        List<CartOpeningLine> lines = lineRepository.findByOpeningId(opening.getId());
        Cart cart = opening.getCart();

        // Calcular cumplimiento (misma lógica que CartOpeningService.toResponse)
        int totalRequired = 0;
        int totalFound    = 0;

        if (cart.getProtocol() != null) {
            Map<Long, Integer> foundByItem = lines.stream()
                    .filter(CartOpeningLine::isPresent)
                    .collect(Collectors.groupingBy(
                            l -> l.getItemCatalog().getId(),
                            Collectors.summingInt(CartOpeningLine::getQuantityFound)));

            for (ProtocolItem pi : cart.getProtocol().getItems()) {
                int req   = pi.getRequiredQuantity();
                int found = foundByItem.getOrDefault(pi.getItemCatalog().getId(), 0);
                totalRequired += req;
                totalFound    += Math.min(found, req);
            }
        }

        boolean compliant = totalRequired > 0 && totalFound == totalRequired;

        return DashboardResponse.RecentOpening.builder()
                .id(opening.getId())
                .cartId(cart.getId())
                .cartName(cart.getName())
                .cartLocation(cart.getLocation())
                .openingDate(opening.getOpeningDate())
                .openingReasonDisplayName(opening.getOpeningReason().getDisplayName())
                .status(opening.getStatus())
                .compliant(compliant)
                .totalRequired(totalRequired)
                .totalFound(totalFound)
                .build();
    }

    // ── Catálogo ──────────────────────────────────────────────────────────────

    private DashboardResponse.CatalogStats buildCatalogStats() {
        return DashboardResponse.CatalogStats.builder()
                .totalActiveItems(catalogRepository.countByActiveTrue())
                .totalLots(lotRepository.count())
                .build();
    }
}
