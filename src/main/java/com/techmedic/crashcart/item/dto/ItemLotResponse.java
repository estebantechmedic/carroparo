package com.techmedic.crashcart.item.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;

@Data
@Builder
public class ItemLotResponse {

    private Long id;
    private Long itemCatalogId;
    private String itemName;
    private String lotNumber;
    private LocalDate expirationDate;
    // Código generado por la app — este es el que se imprime en la etiqueta
    private String internalBarcode;
    private boolean expiringSoon;
}
