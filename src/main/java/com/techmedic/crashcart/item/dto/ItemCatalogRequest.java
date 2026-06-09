package com.techmedic.crashcart.item.dto;

import com.techmedic.crashcart.item.ItemCategory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ItemCatalogRequest {

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 200, message = "El nombre no puede superar 200 caracteres")
    private String name;

    @NotNull(message = "La categoría es obligatoria")
    private ItemCategory category;

    @Size(max = 50, message = "El registro INVIMA no puede superar 50 caracteres")
    private String invimaRegistry;

    // Solo para equipos biomédicos (ej: TM-UG-026)
    @Size(max = 30)
    private String inventoryCode;

    // false para equipos biomédicos y algunos "otros" que no manejan lote
    private boolean requiresLot = true;
}
