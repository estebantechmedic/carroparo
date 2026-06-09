package com.techmedic.crashcart.cart.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CartRequest {

    @NotBlank(message = "El nombre del carro es obligatorio")
    @Size(max = 100)
    private String name;

    @NotBlank(message = "La ubicación es obligatoria")
    @Size(max = 100)
    private String location;

    // Opcional al crear — se puede asignar después
    private Long protocolId;
}
