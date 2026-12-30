package com.example.gestionhostelera.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.beans.factory.annotation.Value;
import com.example.gestionhostelera.services.UsuarioService;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Component;
import com.example.gestionhostelera.models.Hotel;
import com.example.gestionhostelera.models.Habitacion;
import com.example.gestionhostelera.services.HotelService;
import com.example.gestionhostelera.services.HabitacionService;

@Component
public class DatosIniciales implements CommandLineRunner {
    private final HotelService hotelService;
    private final HabitacionService habitacionService;
    private final UsuarioService usuarioService;
    @Value("${hotel.admin.email}")
    private String adminCorreo;
    @Value("${hotel.admin.password}")
    private String adminPassword;

    public DatosIniciales(HotelService hotelService, HabitacionService habitacionService, UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
        this.hotelService = hotelService;
        this.habitacionService = habitacionService;
    }

    @Override
    @Transactional
    public void run(String... args) {
        usuarioService.crearAdministradorInicial(adminCorreo, adminPassword);
        // Dos hoteles de ejemplo y cuatro habitaciones en cada uno.
        if (!hotelService.listarHoteles().isEmpty()) return;
        Hotel mallorca = new Hotel(1, "Hotel Mirador", "Palma de Mallorca", 4, true);
        Hotel serra = new Hotel(2, "Hotel Jardín", "Sóller", 3, true);
        hotelService.guardarHotel(mallorca);
        hotelService.guardarHotel(serra);

        habitacionService.guardarHabitacion(new Habitacion(1, 101, "Individual", 1, 65, "Habitación acogedora y luminosa", true, mallorca));
        habitacionService.guardarHabitacion(new Habitacion(2, 102, "Doble", 2, 95, "Cama doble y balcón", true, mallorca));
        habitacionService.guardarHabitacion(new Habitacion(3, 103, "Doble", 2, 110, "Vistas al mar", true, mallorca));
        habitacionService.guardarHabitacion(new Habitacion(4, 104, "Suite", 4, 180, "Suite familiar con terraza", true, mallorca));
        habitacionService.guardarHabitacion(new Habitacion(5, 201, "Individual", 1, 60, "Habitación tranquila", true, serra));
        habitacionService.guardarHabitacion(new Habitacion(6, 202, "Doble", 2, 90, "Vistas a la montaña", true, serra));
        habitacionService.guardarHabitacion(new Habitacion(7, 203, "Doble", 3, 115, "Habitación amplia", true, serra));
        habitacionService.guardarHabitacion(new Habitacion(8, 204, "Suite", 4, 165, "Suite con salón", true, serra));
    }
}
