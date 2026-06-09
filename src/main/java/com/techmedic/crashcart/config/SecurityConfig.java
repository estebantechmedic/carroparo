package com.techmedic.crashcart.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            // Activa el CorsFilter de Spring Security usando el bean CorsConfigurationSource
            // definido en CorsConfig. Este filtro se ejecuta ANTES de la autenticación,
            // por lo que los preflight OPTIONS reciben respuesta 200 sin requerir login.
            .cors(Customizer.withDefaults())
            .authorizeHttpRequests(auth -> auth
                // Swagger siempre accesible
                .requestMatchers(
                    "/swagger-ui.html",
                    "/swagger-ui/**",
                    "/v3/api-docs/**"
                ).permitAll()
                // Login y logout accesibles sin autenticar
                .requestMatchers("/api/auth/**").permitAll()
                // Endpoint WebSocket (SockJS usa /ws/** durante el handshake)
                .requestMatchers("/ws/**").permitAll()
                // Configuración del sistema: solo ADMIN
                .requestMatchers("/api/settings/**").hasRole("ADMIN")
                // Todo lo demás requiere autenticación (cualquier rol)
                .anyRequest().authenticated()
            )
            // Cuando no está autenticado devuelve 401 (no redirige al login HTML)
            .exceptionHandling(ex -> ex
                .authenticationEntryPoint(
                    new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED))
            );

        return http.build();
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
