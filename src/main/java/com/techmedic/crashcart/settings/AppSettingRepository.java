package com.techmedic.crashcart.settings;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AppSettingRepository extends JpaRepository<AppSetting, String> {
    // findById(String key) ya viene heredado de JpaRepository
    // No necesitamos métodos adicionales por ahora
}
