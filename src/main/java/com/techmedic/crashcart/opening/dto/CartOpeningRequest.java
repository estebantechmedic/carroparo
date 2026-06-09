package com.techmedic.crashcart.opening.dto;

import com.techmedic.crashcart.opening.OpeningReason;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;

@Data
public class CartOpeningRequest {

    @NotNull(message = "El carro es obligatorio")
    private Long cartId;

    @NotNull(message = "La fecha es obligatoria")
    private LocalDate openingDate;

    @NotNull(message = "El motivo de apertura es obligatorio")
    private OpeningReason openingReason;

    // Solo si el motivo es OTRO
    @Size(max = 200)
    private String otherReasonDetail;

    @Size(max = 30)
    private String openingLockNumber;

    // ID del usuario que verifica (debe existir en la base de datos)
    private Long verifiedById;

    @Size(max = 100)
    private String witnessedByName;

    @Size(max = 100)
    private String witnessedByPosition;
}
