package com.techmedic.crashcart.opening.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;

@Data
@Builder
public class CartOpeningLineResponse {

    private Long id;
    private Long itemCatalogId;
    private String itemName;
    private String itemCategory;
    private String lotNumber;
    private LocalDate expirationDate;
    private String internalBarcode;
    private int quantityFound;
    private boolean present;
    private boolean expiringSoon;
    private LocalDate maintenanceDate;
    private String observations;
}
