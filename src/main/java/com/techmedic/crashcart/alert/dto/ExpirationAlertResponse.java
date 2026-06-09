package com.techmedic.crashcart.alert.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;

@Data
@Builder
public class ExpirationAlertResponse {
    private Long lotId;
    private String internalBarcode;
    private Long itemId;
    private String itemName;
    private String itemCategory;
    private String lotNumber;
    private LocalDate expirationDate;
    private long daysUntilExpiry; // negativo si ya está vencido
    private boolean expired;
    private int alertThresholdDays; // cuántos días configurados para la alerta
}
