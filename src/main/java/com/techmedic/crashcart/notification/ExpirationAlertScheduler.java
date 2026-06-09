package com.techmedic.crashcart.notification;

import com.techmedic.crashcart.alert.AlertService;
import com.techmedic.crashcart.alert.dto.ExpirationAlertResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class ExpirationAlertScheduler {

    private final AlertService alertService;
    private final NotificationService notificationService;

    // Se ejecuta cada hora. Si hay lotes por vencer, los transmite al tópico WebSocket.
    // fixedRate está en milisegundos: 3_600_000 = 1 hora
    @Scheduled(fixedRate = 3_600_000, initialDelay = 30_000)
    public void broadcastExpirationAlerts() {
        List<ExpirationAlertResponse> alerts = alertService.getExpiringLots();
        if (!alerts.isEmpty()) {
            log.debug("Transmitiendo {} alertas de vencimiento por WebSocket", alerts.size());
            notificationService.notifyExpirationAlerts(alerts);
        }
    }
}
