package com.techmedic.crashcart.notification.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
public class ScanLineNotification {
    private Long openingId;
    private String itemName;
    private String itemCategory;
    private String barcode;          // null si la línea fue manual
    private String lotNumber;
    private LocalDate expirationDate;
    private int quantityFound;
    private LocalDateTime timestamp;
}
