package com.techmedic.crashcart.settings;

import com.techmedic.crashcart.settings.dto.AppSettingRequest;
import com.techmedic.crashcart.settings.dto.AppSettingResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/settings")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AppSettingController {

    private final AppSettingService settingService;

    @GetMapping
    public ResponseEntity<List<AppSettingResponse>> getAllSettings() {
        return ResponseEntity.ok(settingService.findAll());
    }

    @PutMapping("/{key}")
    public ResponseEntity<AppSettingResponse> updateSetting(
            @PathVariable String key,
            @Valid @RequestBody AppSettingRequest request) {
        return ResponseEntity.ok(settingService.updateSetting(key, request));
    }
}
