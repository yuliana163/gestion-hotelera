package com.example.gestionhostelera;

import com.example.gestionhostelera.models.Habitacion;
import com.example.gestionhostelera.models.Hotel;
import com.example.gestionhostelera.models.Reserva;
import com.example.gestionhostelera.models.Usuario;
import com.example.gestionhostelera.repositories.HabitacionRepository;
import com.example.gestionhostelera.repositories.HotelRepository;
import com.example.gestionhostelera.repositories.ReservaRepository;
import com.example.gestionhostelera.repositories.UsuarioRepository;
import com.example.gestionhostelera.services.HabitacionService;
import com.example.gestionhostelera.services.HotelService;
import com.example.gestionhostelera.services.ReservaService;
import com.example.gestionhostelera.services.UsuarioService;
import java.time.LocalDate;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.security.crypto.password.PasswordEncoder;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:hoteltest;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class PersistenciaTest {
    @DynamicPropertySource
    static void credenciales(DynamicPropertyRegistry registry) {
        registry.add("hotel.admin.password", () -> UUID.randomUUID().toString());
    }

    @Autowired HotelService hotelService;
    @Autowired HabitacionService habitacionService;
    @Autowired UsuarioService usuarioService;
    @Autowired ReservaService reservaService;
    @Autowired HotelRepository hoteles;
    @Autowired HabitacionRepository habitaciones;
    @Autowired UsuarioRepository usuarios;
    @Autowired ReservaRepository reservas;
    @Autowired PasswordEncoder encoder;

    @Test
    void guardaYConsultaDatosEnLaBaseDeDatos() {
        Hotel hotel = new Hotel(100, "Hotel de pruebas", "Palma", 4, true);
        hotelService.guardarHotel(hotel);
        assertEquals("Hotel de pruebas", hoteles.findById(100).orElseThrow().getNombre());
        hotel.setNombre("Hotel actualizado");
        hotelService.modificarHotel(hotel);
        assertEquals("Hotel actualizado", hoteles.findById(100).orElseThrow().getNombre());

        Habitacion habitacion = new Habitacion(100, 301, "Doble", 2, 80, "Habitación de pruebas", true, hotel);
        habitacionService.guardarHabitacion(habitacion);
        assertEquals(100, habitaciones.findById(100).orElseThrow().getHotel().getId());

        String correo = "cliente@hotel.test";
        String clave = UUID.randomUUID().toString();
        usuarioService.registrar("Cliente de pruebas", correo, clave, clave);
        Usuario cliente = usuarios.findByCorreoElectronicoIgnoreCase(correo).orElseThrow();
        assertNotEquals(clave, cliente.getContrasena());
        assertTrue(encoder.matches(clave, cliente.getContrasena()));
        assertEquals(correo, usuarioService.loadUserByUsername(correo).getUsername());

        Reserva reserva = new Reserva();
        reserva.setCliente(cliente);
        reserva.setHabitacion(habitacion);
        reserva.setFechaEntrada(LocalDate.now().plusDays(1));
        reserva.setFechaSalida(LocalDate.now().plusDays(3));
        reserva.setNumeroHuespedes(2);
        reservaService.guardarReserva(reserva);
        assertTrue(reserva.getId() > 0);
        assertEquals(160, reservas.findById(reserva.getId()).orElseThrow().getImporteTotal(), 0.01);
        assertFalse(reservaService.habitacionDisponible(100, reserva.getFechaEntrada(), reserva.getFechaSalida()));

        reservaService.cambiarEstado(reserva.getId(), "CONFIRMADA");
        assertEquals("CONFIRMADA", reservas.findById(reserva.getId()).orElseThrow().getEstado());
        assertThrows(IllegalArgumentException.class, () -> habitacionService.eliminarHabitacion(100));
        assertEquals(1, reservaService.reservasDelCliente(correo).size());
        usuarioService.desactivarUsuario(correo);
        assertFalse(usuarioService.loadUserByUsername(correo).isEnabled());
    }
}
