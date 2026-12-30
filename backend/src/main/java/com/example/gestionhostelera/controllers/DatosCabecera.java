package com.example.gestionhostelera.controllers;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.security.core.Authentication;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.ui.Model;

// Datos comunes del menú en todas las páginas.
@ControllerAdvice
public class DatosCabecera {
    @ModelAttribute
    public void menu(Model model, Authentication authentication) {
        boolean autenticado = authentication != null
                && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken);
        boolean esAdmin = autenticado && authentication.getAuthorities().stream()
                .anyMatch(rol -> rol.getAuthority().equals("ROLE_ADMIN"));
        model.addAttribute("autenticado", autenticado);
        model.addAttribute("esAdmin", esAdmin);
    }
}
