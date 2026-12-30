package com.example.gestionhostelera.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {
    // Cifra las contraseñas con BCrypt
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Configura los permisos y el inicio de sesión
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.cors(Customizer.withDefaults())
                .authorizeHttpRequests(a -> a
                // Páginas públicas
                .requestMatchers("/", "/registro", "/login", "/css/**", "/preferencia", "/catalogo/**", "/403").permitAll()
                // API de hoteles y habitaciones: consultas públicas
                .requestMatchers(HttpMethod.GET, "/hoteles", "/hoteles/*", "/habitaciones", "/habitaciones/*").permitAll()
                // Modificaciones de hoteles y habitaciones: solo ADMIN
                .requestMatchers("/hoteles/**", "/habitaciones/**", "/gestion-habitaciones/**").hasRole("ADMIN")
                // Administración: solo ADMIN
                .requestMatchers("/admin/**", "/api/admin/**").hasRole("ADMIN")
                // API de reservas: consultas para usuarios autenticados
                .requestMatchers(HttpMethod.GET, "/api/reservas/**").authenticated()
                // API de reservas: creación solo para CLIENTE
                .requestMatchers(HttpMethod.POST, "/api/reservas").hasRole("CLIENTE")
                // Otras operaciones REST de reservas: solo ADMIN
                .requestMatchers("/api/reservas/**").hasRole("ADMIN")
                // Crear reservas desde la web: solo CLIENTE
                .requestMatchers("/reservas/nueva/**", "/reservas/guardar").hasRole("CLIENTE")
                // Consultar reservas web: usuarios autenticados
                .requestMatchers("/perfil", "/perfil/**", "/reservas/**").authenticated()
                // Cualquier otra página requiere iniciar sesión
                .anyRequest().authenticated()
        )
        .formLogin(f -> f
                .loginPage("/login")
                .defaultSuccessUrl("/", true)
                .permitAll()
        )
        .exceptionHandling(e -> e.accessDeniedPage("/403"))
        .logout(l -> l.logoutSuccessUrl("/login?salida"));
        return http.build();
    }
}
