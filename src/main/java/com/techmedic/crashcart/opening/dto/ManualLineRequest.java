package com.techmedic.crashcart.opening.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;

@Data
public class ManualLineRequest {

    @NotNull(message = "El ítem es obligatorio")
    private Long itemCatalogId;

    @Size(max = 50)
    private String lotNumber;

    private LocalDate expirationDate;

    // Para equipos biomédicos: fecha del último mantenimiento preventivo
    private LocalDate maintenanceDate;

    @Min(1)
    private int quantity = 1;

    private boolean present = true;

    @Size(max = 500)
    private String observations;
}
