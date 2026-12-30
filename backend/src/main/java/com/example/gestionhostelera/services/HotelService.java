package com.example.gestionhostelera.services;

import com.example.gestionhostelera.repositories.HotelRepository;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import com.example.gestionhostelera.models.Hotel;
import org.springframework.stereotype.Service;

@Service
public class HotelService {
    private final HotelRepository hotelRepository;
    private final HabitacionService habitacionService;

    // Constructor
    public HotelService(HabitacionService habitacionService, HotelRepository hotelRepository) {
        this.hotelRepository = hotelRepository;
        this.habitacionService = habitacionService;
    }

    // Devuelve la lista de hoteles
    public List<Hotel> listarHoteles() {
        return hotelRepository.findAll();
    }

    // Comprueba que los datos de un hotel sean correctos
    public void validarHotel(Hotel hotel) {
        if (hotel == null) {
            throw new IllegalArgumentException("El hotel no puede estar vacío");
        }
        if (hotel.getNombre() == null || hotel.getNombre().isBlank()) {
            throw new IllegalArgumentException("El nombre es obligatorio");
        }
        if (hotel.getUbicacion() == null || hotel.getUbicacion().isBlank()) {
            throw new IllegalArgumentException("La ubicación es obligatoria");
        }
        if (hotel.getCategoria() < 1 || hotel.getCategoria() > 5) {
            throw new IllegalArgumentException("La categoría debe estar entre 1 y 5");
        }
    }

    // Guarda un hotel comprobando sus datos
    @Transactional
    public void guardarHotel(Hotel hotel) {
        validarHotel(hotel);
        if (buscarHotel(hotel.getId()) != null) {
            throw new IllegalArgumentException("Ya existe un hotel con ese ID");
        }
        hotelRepository.save(hotel);
    }

    // Busca un hotel por su ID
    public Hotel buscarHotel(int id) {
        return hotelRepository.findById(id).orElse(null);
    }

    // Elimina un hotel si existe y no tiene habitaciones
    @Transactional
    public void eliminarHotel(int id) {
        Hotel hotel = buscarHotel(id);
        if (hotel == null) {
            throw new IllegalArgumentException("El hotel no existe");
        }
        for (var habitacion : habitacionService.listarHabitaciones()) {
            if (habitacion.getHotel() != null && habitacion.getHotel().getId() == id) {
                throw new IllegalArgumentException("No puedes eliminar un hotel que tiene habitaciones");
            }
        }
        hotelRepository.delete(hotel);
    }

    // Modifica los datos de un hotel existente
    @Transactional
    public void modificarHotel(Hotel hotelModificado) {
        validarHotel(hotelModificado);
        Hotel hotel = buscarHotel(hotelModificado.getId());
        if (hotel == null) {
            throw new IllegalArgumentException("El hotel no existe");
        }
        hotel.setNombre(hotelModificado.getNombre());
        hotel.setUbicacion(hotelModificado.getUbicacion());
        hotel.setCategoria(hotelModificado.getCategoria());
        hotel.setEstado(hotelModificado.isEstado());
        hotelRepository.save(hotel);
    }
}