package com.example.gestionhostelera.controllers;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.example.gestionhostelera.models.Hotel;
import com.example.gestionhostelera.services.HotelService;

@RestController
@RequestMapping("/hoteles")
public class HotelController {
    // Servicio que usamos para gestionar los hoteles
    private final HotelService hotelService;

    // Recibimos el servicio de hoteles
    public HotelController(HotelService hotelService) {
        this.hotelService = hotelService;
    }

    // Muestra todos los hoteles
    @GetMapping
    public List<Hotel> listarHoteles() {
        return hotelService.listarHoteles();
    }

    // Guarda un hotel nuevo
    @PostMapping
    public ResponseEntity<?> guardarHotel(@RequestBody Hotel hotel) {
        try {
            hotelService.guardarHotel(hotel);
            return ResponseEntity.status(HttpStatus.CREATED).body(hotel);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(e.getMessage().contains("Ya existe") ? HttpStatus.CONFLICT : HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    // Busca un hotel por su ID
    @GetMapping("/{id}")
    public ResponseEntity<?> buscarHotel(@PathVariable int id) {
        Hotel hotel = hotelService.buscarHotel(id);
        if (hotel == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("El hotel no existe");
        }
        return ResponseEntity.ok(hotel);
    }

    // Elimina un hotel por su ID
    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminarHotel(@PathVariable int id) {
        if (hotelService.buscarHotel(id) == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("El hotel no existe");
        }
        try {
            hotelService.eliminarHotel(id);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        }
    }

    // Modifica los datos de un hotel
    @PutMapping("/{id}")
    public ResponseEntity<?> modificarHotel(@PathVariable int id, @RequestBody Hotel hotel) {
        if (hotelService.buscarHotel(id) == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("El hotel no existe");
        }
        try {
            hotel.setId(id);
            hotelService.modificarHotel(hotel);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
