package com.techmedic.crashcart.settings;

import com.techmedic.crashcart.settings.dto.AppSettingRequest;
import com.techmedic.crashcart.settings.dto.AppSettingResponse;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class AppSettingService {

    private final AppSettingRepository repository;

    // Clave estándar para el umbral de alerta de vencimiento
    public static final String KEY_ALERT_DAYS = "alert_days_before_expiry";

    // Devuelve cuántos días antes del vencimiento se debe alertar
    // Si la clave no existe en BD (nunca debería pasar tras DataInitializer), retorna 90 por seguridad
    public int getDaysBeforeExpiryAlert() {
        return repository.findById(KEY_ALERT_DAYS)
                .map(s -> {
                    try {
                        return Integer.parseInt(s.getSettingValue());
                    } catch (NumberFormatException e) {
                        return 90;
                    }
                })
                .orElse(90);
    }

    @Transactional(readOnly = true)
    public List<AppSettingResponse> findAll() {
        return repository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public AppSettingResponse updateSetting(String key, AppSettingRequest request) {
        AppSetting setting = repository.findById(Objects.requireNonNull(key))
                .orElseThrow(() -> new EntityNotFoundException(
                        "Configuración no encontrada: " + key));

        setting.setSettingValue(request.getValue());
        setting.setUpdatedAt(LocalDateTime.now());
        return toResponse(repository.save(setting));
    }

    private AppSettingResponse toResponse(AppSetting s) {
        return AppSettingResponse.builder()
                .key(s.getSettingKey())
                .value(s.getSettingValue())
                .description(s.getDescription())
                .updatedAt(s.getUpdatedAt())
                .build();
    }
}
