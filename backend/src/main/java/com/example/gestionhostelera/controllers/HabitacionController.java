package com.example.gestionhostelera.controllers;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.example.gestionhostelera.models.Habitacion;
import com.example.gestionhostelera.services.HabitacionService;

@RestController
@RequestMapping("/habitaciones")
public class HabitacionController {
    // Servicio que usamos para gestionar las habitaciones
    private final HabitacionService habitacionService;

    // Recibimos el servicio de habitaciones
    public HabitacionController(HabitacionService habitacionService) {
        this.habitacionService = habitacionService;
    }

    // Muestra todas las habitaciones
    @GetMapping
    public List<Habitacion> listarHabitaciones() {
        return habitacionService.listarHabitaciones();
    }

    // Guarda una habitación nueva
    @PostMapping
    public ResponseEntity<?> guardarHabitacion(@RequestBody Habitacion habitacion) {
        try {
            habitacionService.guardarHabitacion(habitacion);
            return ResponseEntity.status(HttpStatus.CREATED).body(habitacion);
        } catch (IllegalArgumentException e) {
            if (e.getMessage().startsWith("Ya existe")) {
                return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
            }
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Busca una habitación por su ID
    @GetMapping("/{id}")
    public ResponseEntity<?> buscarHabitacion(@PathVariable int id) {
        Habitacion habitacion = habitacionService.buscarHabitacion(id);
        if (habitacion == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("La habitación no existe");
        }
        return ResponseEntity.ok(habitacion);
    }

    // Elimina una habitación por su ID
    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminarHabitacion(@PathVariable int id) {
        if (habitacionService.buscarHabitacion(id) == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("La habitación no existe");
        }
        try {
            habitacionService.eliminarHabitacion(id);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        }
    }

    // Modifica los datos de una habitación
    @PutMapping("/{id}")
    public ResponseEntity<?> modificarHabitacion(@PathVariable int id, @RequestBody Habitacion habitacion) {
        if (habitacionService.buscarHabitacion(id) == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("La habitación no existe");
        }
        try {
            habitacion.setId(id);
            habitacionService.modificarHabitacion(habitacion);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            if (e.getMessage().startsWith("Ya existe")) {
                return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
            }
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
