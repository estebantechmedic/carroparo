package com.techmedic.crashcart.alert;

import com.techmedic.crashcart.alert.dto.ExpirationAlertResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/alerts")
@RequiredArgsConstructor
public class AlertController {

    private final AlertService alertService;

    // Devuelve todos los lotes vencidos o por vencer dentro del período configurado.
    // Accesible para cualquier usuario autenticado (enfermera, farmacéutica, auditor, admin).
    @GetMapping("/expiring")
    public ResponseEntity<List<ExpirationAlertResponse>> getExpiringLots() {
        return ResponseEntity.ok(alertService.getExpiringLots());
    }
}
