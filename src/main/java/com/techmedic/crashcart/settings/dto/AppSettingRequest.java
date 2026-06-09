package com.techmedic.crashcart.settings.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AppSettingRequest {

    @NotBlank(message = "El valor no puede estar vacío")
    private String value;
}
