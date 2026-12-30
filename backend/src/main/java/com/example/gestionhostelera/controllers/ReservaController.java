package com.example.gestionhostelera.controllers;

import java.security.Principal;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import com.example.gestionhostelera.models.Habitacion;
import com.example.gestionhostelera.models.Reserva;
import com.example.gestionhostelera.models.Usuario;
import com.example.gestionhostelera.services.HabitacionService;
import com.example.gestionhostelera.services.ReservaService;
import com.example.gestionhostelera.services.UsuarioService;

@RestController
@RequestMapping("/api/reservas")
public class ReservaController {
    private final ReservaService reservaService;
    private final HabitacionService habitacionService;
    private final UsuarioService usuarioService;

    // Recibimos los servicios
    public ReservaController(ReservaService reservaService, HabitacionService habitacionService, UsuarioService usuarioService) {
        this.reservaService = reservaService;
        this.habitacionService = habitacionService;
        this.usuarioService = usuarioService;
    }

    // Comprueba si el usuario es administrador
    private boolean esAdmin(Authentication authentication) {
        return authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    }

    // Muestra todas las reservas al administrador y solo las propias al cliente
    @GetMapping
    public List<Reserva> listarReservas(Authentication authentication) {
        if (esAdmin(authentication)) {
            return reservaService.listarReservas();
        }
        return reservaService.reservasDelCliente(authentication.getName());
    }

    // Busca una reserva comprobando los permisos del usuario
    @GetMapping("/{id}")
    public ResponseEntity<?> buscarReserva(@PathVariable int id, Authentication authentication) {
        Reserva reserva = reservaService.buscarReserva(id);
        if (reserva == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("La reserva no existe");
        }
        if (!esAdmin(authentication) && !reserva.getCliente().getCorreoElectronico().equalsIgnoreCase(authentication.getName())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("No puedes consultar esta reserva");
        }
        return ResponseEntity.ok(reserva);
    }

    // Guarda una reserva a nombre del cliente autenticado
    @PostMapping
    public ResponseEntity<?> guardarReserva(@RequestBody Reserva datos, Principal principal) {
        try {
            Usuario cliente = usuarioService.buscarPorCorreo(principal.getName());
            if (cliente == null || !cliente.isEstado() || !"CLIENTE".equals(cliente.getRol())) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body("No puedes crear reservas");
            }
            if (datos == null || datos.getHabitacion() == null) {
                return ResponseEntity.badRequest().body("Debes indicar una habitación");
            }
            Habitacion habitacion = habitacionService.buscarHabitacion(datos.getHabitacion().getId());
            if (habitacion == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("La habitación no existe");
            }
            Reserva reserva = new Reserva();
            reserva.setCliente(cliente);
            reserva.setHabitacion(habitacion);
            reserva.setFechaEntrada(datos.getFechaEntrada());
            reserva.setFechaSalida(datos.getFechaSalida());
            reserva.setNumeroHuespedes(datos.getNumeroHuespedes());
            reservaService.guardarReserva(reserva);
            return ResponseEntity.status(HttpStatus.CREATED).body(reserva);
        } catch (IllegalArgumentException e) {
            if (e.getMessage() != null && e.getMessage().contains("ya está reservada")) {
                return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
            }
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Cambia el estado de una reserva, solo para administradores
    @PutMapping("/{id}/estado")
    public ResponseEntity<?> cambiarEstado(@PathVariable int id, @RequestBody Map<String, String> datos) {
        if (reservaService.buscarReserva(id) == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("La reserva no existe");
        }
        try {
            reservaService.cambiarEstado(id, datos.get("estado"));
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        }
    }

    // Impide eliminar reservas para conservar su historial
    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminarReserva(@PathVariable int id) {
        if (reservaService.buscarReserva(id) == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("La reserva no existe");
        }
        return ResponseEntity.status(HttpStatus.CONFLICT).body("Las reservas no se eliminan; deben conservar su historial");
    }
}
