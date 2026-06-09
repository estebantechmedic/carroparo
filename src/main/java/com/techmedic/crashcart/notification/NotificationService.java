package com.techmedic.crashcart.notification;

import com.techmedic.crashcart.alert.dto.ExpirationAlertResponse;
import com.techmedic.crashcart.notification.dto.CartStatusNotification;
import com.techmedic.crashcart.notification.dto.ScanLineNotification;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@SuppressWarnings("null")
public class NotificationService {

    private final SimpMessagingTemplate messagingTemplate;

    // Notifica a todos los clientes que el estado de un carro cambió (abierto o sellado)
    public void notifyCartStatus(CartStatusNotification notification) {
        messagingTemplate.convertAndSend("/topic/carts/status", notification);
    }

    // Notifica a los clientes que siguen una apertura específica que se escaneó un ítem
    public void notifyScanLine(Long openingId, ScanLineNotification notification) {
        messagingTemplate.convertAndSend("/topic/openings/" + openingId + "/lines", notification);
    }

    // Transmite la lista actualizada de lotes próximos a vencer
    public void notifyExpirationAlerts(List<ExpirationAlertResponse> alerts) {
        messagingTemplate.convertAndSend("/topic/alerts/expiring", alerts);
    }
}
