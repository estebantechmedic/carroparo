package com.techmedic.crashcart.config;

import com.techmedic.crashcart.settings.AppSetting;
import com.techmedic.crashcart.settings.AppSettingRepository;
import com.techmedic.crashcart.settings.AppSettingService;
import com.techmedic.crashcart.user.AppUser;
import com.techmedic.crashcart.user.UserRepository;
import com.techmedic.crashcart.user.UserRole;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AppSettingRepository settingRepository;

    @Override
    @SuppressWarnings("null") // builder() nunca retorna null — falso positivo del análisis estático
    public void run(String... args) {
        // Crea el usuario admin solo si no existe ningún usuario en el sistema
        if (userRepository.count() == 0) {
            AppUser admin = AppUser.builder()
                    .username("admin")
                    .password(passwordEncoder.encode("Admin123$"))
                    .fullName("Administrador del Sistema")
                    .position("Administrador")
                    .role(UserRole.ADMIN)
                    .build();
            userRepository.save(admin);
            System.out.println(">>> Usuario admin creado. Contraseña: Admin123$");
        }

        // Inserta la configuración de alertas de vencimiento si no existe
        if (!settingRepository.existsById(AppSettingService.KEY_ALERT_DAYS)) {
            settingRepository.save(AppSetting.builder()
                    .settingKey(AppSettingService.KEY_ALERT_DAYS)
                    .settingValue("90")
                    .description("Días de anticipación para alertas de vencimiento de lotes")
                    .updatedAt(LocalDateTime.now())
                    .build());
            System.out.println(">>> Configuración de alertas inicializada: 90 días");
        }
    }
}
