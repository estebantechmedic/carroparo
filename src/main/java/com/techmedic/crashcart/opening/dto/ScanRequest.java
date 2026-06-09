package com.techmedic.crashcart.opening.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ScanRequest {

    @NotBlank(message = "El código de barras es obligatorio")
    private String barcode;
}
