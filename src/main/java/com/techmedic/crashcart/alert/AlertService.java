package com.techmedic.crashcart.alert;

import com.techmedic.crashcart.alert.dto.ExpirationAlertResponse;
import com.techmedic.crashcart.item.ItemLot;
import com.techmedic.crashcart.item.ItemLotRepository;
import com.techmedic.crashcart.settings.AppSettingService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AlertService {

    private final ItemLotRepository lotRepository;
    private final AppSettingService settingService;

    @Transactional(readOnly = true)
    public List<ExpirationAlertResponse> getExpiringLots() {
        int alertDays = settingService.getDaysBeforeExpiryAlert();
        LocalDate threshold = LocalDate.now().plusDays(alertDays);

        // La consulta devuelve lotes con expirationDate <= threshold, ordenados por fecha ASC.
        // Eso incluye tanto los ya vencidos como los que vencen dentro del período configurado.
        List<ItemLot> lots = lotRepository.findExpiringBefore(threshold);

        return lots.stream()
                .map(lot -> {
                    long daysUntil = ChronoUnit.DAYS.between(LocalDate.now(), lot.getExpirationDate());
                    return ExpirationAlertResponse.builder()
                            .lotId(lot.getId())
                            .internalBarcode(lot.getInternalBarcode())
                            .itemId(lot.getItemCatalog().getId())
                            .itemName(lot.getItemCatalog().getName())
                            .itemCategory(lot.getItemCatalog().getCategory().getDisplayName())
                            .lotNumber(lot.getLotNumber())
                            .expirationDate(lot.getExpirationDate())
                            .daysUntilExpiry(daysUntil)
                            .expired(daysUntil < 0)
                            .alertThresholdDays(alertDays)
                            .build();
                })
                .toList();
    }
}
