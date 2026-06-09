package com.techmedic.crashcart.cart.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ProtocolItemRequest {

    @NotNull(message = "El ítem es obligatorio")
    private Long itemCatalogId;

    @Min(value = 1, message = "La cantidad requerida debe ser al menos 1")
    private int requiredQuantity;

    @Size(max = 300)
    private String notes;
}
