package com.techmedic.crashcart.shared;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class ErrorResponse {

    private int status;
    private String error;
    private String message;
    private LocalDateTime timestamp;

    // Solo se usa cuando hay múltiples errores de validación
    private List<String> fieldErrors;
}
