package com.techmedic.crashcart.settings.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class AppSettingResponse {
    private String key;
    private String value;
    private String description;
    private LocalDateTime updatedAt;
}
