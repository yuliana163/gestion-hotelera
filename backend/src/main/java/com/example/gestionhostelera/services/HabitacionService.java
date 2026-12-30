package com.example.gestionhostelera.services;

import com.example.gestionhostelera.repositories.HabitacionRepository;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import com.example.gestionhostelera.models.Habitacion;
import com.example.gestionhostelera.models.Hotel;
import com.example.gestionhostelera.models.Reserva;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;

@Service
public class HabitacionService {
    private final HabitacionRepository habitacionRepository;
    private final ReservaService reservaService;
    private final ObjectProvider<HotelService> hotelService;

    // Constructor
    public HabitacionService(ReservaService reservaService, ObjectProvider<HotelService> hotelService, HabitacionRepository habitacionRepository) {
        this.habitacionRepository = habitacionRepository;
        this.reservaService = reservaService;
        this.hotelService = hotelService;
    }

    // Devuelve la lista de habitaciones
    public List<Habitacion> listarHabitaciones() {
        return habitacionRepository.findAll();
    }

    // Guarda una habitación comprobando sus datos
    @Transactional
    public void guardarHabitacion(Habitacion habitacion) {
        if (habitacion == null) {
            throw new IllegalArgumentException("La habitación no puede estar vacía");
        }
        if (buscarHabitacion(habitacion.getId()) != null) {
            throw new IllegalArgumentException("Ya existe una habitación con ese ID");
        }
        comprobarNumero(habitacion);
        habitacion.setHotel(hotelService.getObject().buscarHotel(habitacion.getHotel().getId()));
        habitacionRepository.save(habitacion);
    }

    // Comprueba los datos y evita números repetidos en un mismo hotel
    public void comprobarNumero(Habitacion nueva) {
        if (nueva == null) {
            throw new IllegalArgumentException("La habitación no puede estar vacía");
        }
        if (nueva.getNumero() <= 0) {
            throw new IllegalArgumentException("El número de habitación debe ser mayor que cero");
        }
        if (nueva.getTipo() == null || nueva.getTipo().isBlank()) {
            throw new IllegalArgumentException("El tipo de habitación es obligatorio");
        }
        if (nueva.getCapacidadMaxima() <= 0) {
            throw new IllegalArgumentException("La capacidad debe ser mayor que cero");
        }
        if (!Double.isFinite(nueva.getPrecioPorNoche()) || nueva.getPrecioPorNoche() <= 0) {
            throw new IllegalArgumentException("El precio debe ser mayor que cero");
        }
        if (nueva.getHotel() == null) {
            throw new IllegalArgumentException("Debes indicar un hotel");
        }
        Hotel hotel = hotelService.getObject().buscarHotel(nueva.getHotel().getId());
        if (hotel == null) {
            throw new IllegalArgumentException("El hotel seleccionado no existe");
        }
        for (Habitacion habitacion : listarHabitaciones()) {
            if (habitacion.getId() != nueva.getId() && habitacion.getHotel() != null
                    && habitacion.getHotel().getId() == hotel.getId()
                    && habitacion.getNumero() == nueva.getNumero()) {
                throw new IllegalArgumentException("Ya existe una habitación con ese número en este hotel");
            }
        }
    }

    // Busca una habitación por su ID
    public Habitacion buscarHabitacion(int id) {
        return habitacionRepository.findById(id).orElse(null);
    }

    // Elimina una habitación si no tiene reservas
    @Transactional
    public void eliminarHabitacion(int id) {
        Habitacion habitacion = buscarHabitacion(id);
        if (habitacion == null) {
            throw new IllegalArgumentException("La habitación no existe");
        }
        for (Reserva reserva : reservaService.listarReservas()) {
            if (reserva.getHabitacion() != null && reserva.getHabitacion().getId() == id) {
                throw new IllegalArgumentException("No se puede eliminar una habitación que tiene reservas");
            }
        }
        habitacionRepository.delete(habitacion);
    }

    // Modifica los datos de una habitación existente
    @Transactional
    public void modificarHabitacion(Habitacion habitacionModificada) {
        if (habitacionModificada == null) {
            throw new IllegalArgumentException("La habitación no puede estar vacía");
        }
        Habitacion habitacion = buscarHabitacion(habitacionModificada.getId());
        if (habitacion == null) {
            throw new IllegalArgumentException("La habitación no existe");
        }
        comprobarNumero(habitacionModificada);
        Hotel hotel = hotelService.getObject().buscarHotel(habitacionModificada.getHotel().getId());
        habitacion.setNumero(habitacionModificada.getNumero());
        habitacion.setTipo(habitacionModificada.getTipo());
        habitacion.setCapacidadMaxima(habitacionModificada.getCapacidadMaxima());
        habitacion.setPrecioPorNoche(habitacionModificada.getPrecioPorNoche());
        habitacion.setDescripcion(habitacionModificada.getDescripcion());
        habitacion.setEstado(habitacionModificada.isEstado());
        habitacion.setHotel(hotel);
        habitacionRepository.save(habitacion);
    }
}
