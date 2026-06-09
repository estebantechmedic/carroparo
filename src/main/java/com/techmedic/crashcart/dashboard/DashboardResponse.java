package com.techmedic.crashcart.dashboard;

import com.techmedic.crashcart.opening.OpeningStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
@Builder
public class DashboardResponse {

    private CartStats    carts;
    private LotStats     lots;
    private OpeningStats openings;
    private CatalogStats catalog;

    @Data @Builder
    public static class CartStats {
        private long total;
        private long sealed;
        private long open;
    }

    @Data @Builder
    public static class LotStats {
        private long total;
        private long expired;      // expirationDate < hoy
        private long expiringSoon; // hoy <= expirationDate <= umbral configurado
        private int  alertThresholdDays;
    }

    @Data @Builder
    public static class OpeningStats {
        private long total;
        private long completed;
        private long inProgress;
        private List<RecentOpening> recent; // últimas 5
    }

    @Data @Builder
    public static class CatalogStats {
        private long totalActiveItems;
        private long totalLots;
    }

    @Data @Builder
    public static class RecentOpening {
        private Long          id;
        private Long          cartId;
        private String        cartName;
        private String        cartLocation;
        private LocalDate     openingDate;
        private String        openingReasonDisplayName;
        private OpeningStatus status;
        private boolean       compliant;
        private int           totalRequired;
        private int           totalFound;
    }
}
