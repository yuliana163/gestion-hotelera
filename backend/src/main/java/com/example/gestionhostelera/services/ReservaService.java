package com.example.gestionhostelera.services;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import com.example.gestionhostelera.repositories.HabitacionRepository;
import com.example.gestionhostelera.repositories.ReservaRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import com.example.gestionhostelera.models.Reserva;
import com.example.gestionhostelera.models.Habitacion;
import com.example.gestionhostelera.models.Usuario;

@Service
public class ReservaService {
    private final ReservaRepository reservaRepository;
    private final HabitacionRepository habitacionRepository;
    private final UsuarioService usuarioService;

    // Constructor
    public ReservaService(HabitacionRepository habitacionRepository, ReservaRepository reservaRepository, UsuarioService usuarioService) {
        this.habitacionRepository = habitacionRepository;
        this.reservaRepository = reservaRepository;
        this.usuarioService = usuarioService;
    }

    // Devuelve todas las reservas
    public synchronized List<Reserva> listarReservas() {
        return reservaRepository.findAll();
    }

    // Busca una reserva por su ID
    public synchronized Reserva buscarReserva(int id) {
        return reservaRepository.findById(id).orElse(null);
    }

    // Devuelve solamente las reservas de un cliente
    public synchronized List<Reserva> reservasDelCliente(String correo) {
        List<Reserva> resultado = new ArrayList<>();
        if (correo == null) {
            return resultado;
        }
        for (Reserva reserva : listarReservas()) {
            if (reserva.getCliente() != null && correo.equalsIgnoreCase(reserva.getCliente().getCorreoElectronico())) {
                resultado.add(reserva);
            }
        }
        return resultado;
    }

    // Comprueba si una habitación está libre en esas fechas
    public synchronized boolean habitacionDisponible(int habitacionId, LocalDate fechaEntrada, LocalDate fechaSalida) {
        if (fechaEntrada == null || fechaSalida == null || !fechaSalida.isAfter(fechaEntrada)) {
            return false;
        }
        for (Reserva reserva : listarReservas()) {
            if (reserva.getHabitacion() != null && reserva.getHabitacion().getId() == habitacionId
                    && ("PENDIENTE".equals(reserva.getEstado()) || "CONFIRMADA".equals(reserva.getEstado()))) {
                if (fechaEntrada.isBefore(reserva.getFechaSalida()) && fechaSalida.isAfter(reserva.getFechaEntrada())) {
                    return false;
                }
            }
        }
        return true;
    }

    // Guarda una nueva reserva
    @Transactional
    public synchronized void guardarReserva(Reserva reserva) {
        if (reserva == null || reserva.getCliente() == null || reserva.getHabitacion() == null) {
            throw new IllegalArgumentException("Faltan datos de la reserva");
        }
        String correo = reserva.getCliente().getCorreoElectronico();
        Usuario cliente = usuarioService.buscarPorCorreo(correo);
        if (cliente == null || !cliente.isEstado() || !"CLIENTE".equals(cliente.getRol())) {
            throw new IllegalArgumentException("El cliente no existe o no está activo");
        }
        Habitacion habitacion = habitacionRepository.buscarParaReservar(reserva.getHabitacion().getId()).orElse(null);
        if (habitacion == null) {
            throw new IllegalArgumentException("La habitación no existe");
        }
        if (!habitacion.isEstado() || habitacion.getHotel() == null || !habitacion.getHotel().isEstado()) {
            throw new IllegalArgumentException("La habitación no está activa");
        }
        if (reserva.getFechaEntrada() == null || reserva.getFechaSalida() == null
                || reserva.getFechaEntrada().isBefore(LocalDate.now())
                || !reserva.getFechaSalida().isAfter(reserva.getFechaEntrada())) {
            throw new IllegalArgumentException("Las fechas no son válidas");
        }
        if (reserva.getNumeroHuespedes() < 1 || reserva.getNumeroHuespedes() > habitacion.getCapacidadMaxima()) {
            throw new IllegalArgumentException("Número de huéspedes no válido");
        }
        if (!habitacionDisponible(habitacion.getId(), reserva.getFechaEntrada(), reserva.getFechaSalida())) {
            throw new IllegalArgumentException("La habitación ya está reservada en esas fechas");
        }
        // PostgreSQL asigna el ID automáticamente.
        reserva.setId(0);
        reserva.setCliente(cliente);
        reserva.setHabitacion(habitacion);
        reserva.setFechaCreacion(LocalDate.now());
        // Guardamos el precio de la habitación en ese momento
        double precio = habitacion.getPrecioPorNoche();
        long noches = ChronoUnit.DAYS.between(reserva.getFechaEntrada(), reserva.getFechaSalida());
        if (!Double.isFinite(precio) || precio <= 0 || !Double.isFinite(noches * precio)) {
            throw new IllegalArgumentException("El precio de la reserva no es válido");
        }
        reserva.setPrecioPorNoche(precio);
        reserva.setImporteTotal(noches * precio);
        reserva.setEstado("PENDIENTE");
        reservaRepository.save(reserva);
    }

    // Cambia el estado de una reserva
    @Transactional
    public synchronized void cambiarEstado(int id, String nuevoEstado) {
        Reserva reserva = buscarReserva(id);
        if (reserva == null) {
            throw new IllegalArgumentException("La reserva no existe");
        }
        String estadoActual = reserva.getEstado();
        // Una reserva pendiente puede confirmarse o cancelarse
        if ("PENDIENTE".equals(estadoActual)) {
            if (!"CONFIRMADA".equals(nuevoEstado) && !"CANCELADA".equals(nuevoEstado)) {
                throw new IllegalArgumentException("No se permite ese cambio de estado");
            }
        // Una reserva confirmada puede finalizarse o cancelarse
        } else if ("CONFIRMADA".equals(estadoActual)) {
            if (!"FINALIZADA".equals(nuevoEstado) && !"CANCELADA".equals(nuevoEstado)) {
                throw new IllegalArgumentException("No se permite ese cambio de estado");
            }
            // No se puede cancelar una estancia ya comenzada
            if ("CANCELADA".equals(nuevoEstado) && !reserva.getFechaEntrada().isAfter(LocalDate.now())) {
                throw new IllegalArgumentException("No se puede cancelar una estancia que ya ha comenzado");
            }
            // Solo se puede finalizar después de la salida
            if ("FINALIZADA".equals(nuevoEstado) && reserva.getFechaSalida().isAfter(LocalDate.now())) {
                throw new IllegalArgumentException("La estancia todavía no ha terminado");
            }
        } else {
            throw new IllegalArgumentException("Una reserva cancelada o finalizada no puede cambiar de estado");
        }
        reserva.setEstado(nuevoEstado);
        reservaRepository.save(reserva);
    }
}