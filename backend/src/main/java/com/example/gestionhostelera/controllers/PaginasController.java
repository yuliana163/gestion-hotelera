package com.example.gestionhostelera.controllers;

import java.security.Principal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import com.example.gestionhostelera.models.Habitacion;
import com.example.gestionhostelera.models.Hotel;
import com.example.gestionhostelera.models.Reserva;
import com.example.gestionhostelera.models.Usuario;
import com.example.gestionhostelera.services.HotelService;
import com.example.gestionhostelera.services.UsuarioService;
import com.example.gestionhostelera.services.HabitacionService;
import com.example.gestionhostelera.services.ReservaService;

@Controller
public class PaginasController {
    private final HotelService hotelService;
    private final UsuarioService usuarioService;
    private final HabitacionService habitacionService;
    private final ReservaService reservaService;
    
    // Recibimos los servicios
    public PaginasController(
            HotelService hotelService,
            UsuarioService usuarioService,
            HabitacionService habitacionService,
            ReservaService reservaService) {
        this.hotelService = hotelService;
        this.usuarioService = usuarioService;
        this.habitacionService = habitacionService;
        this.reservaService = reservaService;
    }

    // Muestra el panel de administración
    @GetMapping("/admin")
    public String panelAdmin() {
        return "admin";
    }

    // Muestra la página principal
    @GetMapping("/")
    public String inicio(Model model, Authentication authentication) {
        model.addAttribute("hoteles", hotelService.listarHoteles());
        model.addAttribute("habitaciones", habitacionService.listarHabitaciones());
        boolean esAdmin = authentication != null
                && authentication.getAuthorities().stream()
                .anyMatch(rol -> rol.getAuthority().equals("ROLE_ADMIN"));
        model.addAttribute("esAdmin", esAdmin);
        return "index";
    }
    
    // Guarda un hotel
    @PostMapping("/hoteles/guardar")
    public String guardarHotel(
            @ModelAttribute Hotel hotel,
            Model model,
            Authentication authentication) {
        try {
            hotelService.guardarHotel(hotel);
            return "redirect:/";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("hoteles", hotelService.listarHoteles());
            model.addAttribute("esAdmin", true);
            return "index";
        }
    }

    // Muestra el formulario de edición de hotel
    @GetMapping("/hoteles/editar/{id}")
    public String editarHotel(@PathVariable int id, Model model) {
        Hotel hotel = hotelService.buscarHotel(id);
        if (hotel == null) {
            return "redirect:/";
        }
        model.addAttribute("hotel", hotel);
        return "editar-hotel";
    }

    // Guarda los cambios de un hotel
    @PostMapping("/hoteles/modificar")
    public String modificarHotel(
            @ModelAttribute Hotel hotel,
            Model model) {
        try {
            hotelService.modificarHotel(hotel);
            return "redirect:/";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("hotel", hotel);
            return "editar-hotel";
        }
    }

    // Elimina un hotel si no tiene habitaciones
    @PostMapping("/hoteles/eliminar/{id}")
    public String eliminarHotel(@PathVariable int id, Model model) {
        try {
            hotelService.eliminarHotel(id);
            return "redirect:/";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("hoteles", hotelService.listarHoteles());
            model.addAttribute("esAdmin", true);
            return "index";
        }
    }

    // Muestra el registro
    @GetMapping("/registro")
    public String registro() {
        return "registro";
    }

    // Registra un cliente
    @PostMapping("/registro")
    public String registrarUsuario(
            @RequestParam String nombre,
            @RequestParam String correoElectronico,
            @RequestParam String contrasena,
            @RequestParam String confirmarContrasena,
            Model model) {
        try {
            usuarioService.registrar(
                    nombre,
                    correoElectronico,
                    contrasena,
                    confirmarContrasena);
            return "redirect:/login?registrado";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
        }
        return "registro";
    }

    // Muestra una página comprensible cuando se deniega el acceso
    @GetMapping("/403")
    public String error403() {
        return "403";
    }

    // Muestra el login
    @GetMapping("/login")
    public String login() {
        return "login";
    }

    // Muestra el perfil y las reservas del usuario
    @GetMapping("/perfil")
    public String perfil(Principal principal, Model model) {
        Usuario usuario =
                usuarioService.buscarPorCorreo(principal.getName());
        if (usuario == null) {
            return "redirect:/";
        }
        model.addAttribute("usuario", usuario);
        model.addAttribute("reservas",
                reservaService.reservasDelCliente(principal.getName()));
        return "perfil";
    }

    // Muestra el formulario para crear administradores
    @GetMapping("/admin/crear-usuario")
    public String mostrarCrearUsuario() {
        return "crear-usuario";
    }

    // Crea un administrador
    @PostMapping("/admin/crear-usuario")
    public String crearUsuario(
            @RequestParam String nombre,
            @RequestParam String correo,
            @RequestParam String password,
            @RequestParam String rol,
            Model model) {
        try {
            usuarioService.crearUsuario(
                    nombre, correo, password, rol);
            model.addAttribute(
                    "mensaje", "Usuario creado correctamente");
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
        }
        return "crear-usuario";
    }

    // Muestra el formulario para desactivar usuarios
    @GetMapping("/admin/desactivar-usuario")
    public String mostrarDesactivarUsuario() {
        return "desactivar-usuario";
    }

    // Desactiva un usuario
    @PostMapping("/admin/desactivar-usuario")
    public String desactivarUsuario(
            @RequestParam String correo,
            Principal principal,
            Model model) {
        try {
            usuarioService.desactivarUsuario(correo, principal.getName());
            model.addAttribute(
                    "mensaje", "Usuario desactivado correctamente");
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
        }
        return "desactivar-usuario";
    }

    // Muestra la gestión de habitaciones
    @GetMapping("/gestion-habitaciones")
    public String gestionHabitaciones(Model model) {
        model.addAttribute(
                "habitaciones", habitacionService.listarHabitaciones());
        model.addAttribute(
                "hoteles", hotelService.listarHoteles());
        return "habitaciones";
    }

    // Guarda una habitación
    @PostMapping("/gestion-habitaciones/guardar")
    public String guardarHabitacion(
            @RequestParam int id,
            @RequestParam int numero,
            @RequestParam String tipo,
            @RequestParam int capacidadMaxima,
            @RequestParam double precioPorNoche,
            @RequestParam String descripcion,
            @RequestParam(defaultValue = "false") boolean estado,
            @RequestParam int hotelId,
            Model model) {
        try {
            Hotel hotel = hotelService.buscarHotel(hotelId);
            if (hotel == null) {
                throw new IllegalArgumentException(
                        "El hotel no existe");
            }
            Habitacion habitacion = new Habitacion(
                    id, numero, tipo, capacidadMaxima,
                    precioPorNoche, descripcion, estado, hotel);
            habitacionService.guardarHabitacion(habitacion);
            return "redirect:/gestion-habitaciones";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute(
                    "habitaciones", habitacionService.listarHabitaciones());
            model.addAttribute(
                    "hoteles", hotelService.listarHoteles());
            return "habitaciones";
        }
    }

    // Muestra el formulario para editar habitación
    @GetMapping("/gestion-habitaciones/editar/{id}")
    public String editarHabitacion(
            @PathVariable int id,
            Model model) {
        Habitacion habitacion =
                habitacionService.buscarHabitacion(id);
        if (habitacion == null) {
            return "redirect:/gestion-habitaciones";
        }
        model.addAttribute("habitacion", habitacion);
        model.addAttribute("hoteles", hotelService.listarHoteles());
        return "editar-habitacion";
    }

    // Modifica una habitación
    @PostMapping("/gestion-habitaciones/modificar")
    public String modificarHabitacion(
            @RequestParam int id,
            @RequestParam int numero,
            @RequestParam String tipo,
            @RequestParam int capacidadMaxima,
            @RequestParam double precioPorNoche,
            @RequestParam String descripcion,
            @RequestParam(defaultValue = "false") boolean estado,
            @RequestParam int hotelId,
            Model model) {
        Habitacion habitacion = new Habitacion(
                id, numero, tipo, capacidadMaxima,
                precioPorNoche, descripcion, estado,
                hotelService.buscarHotel(hotelId));
        try {
            habitacionService.modificarHabitacion(habitacion);
            return "redirect:/gestion-habitaciones";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("habitacion", habitacion);
            model.addAttribute("hoteles", hotelService.listarHoteles());
            return "editar-habitacion";
        }
    }

    // Elimina una habitación y muestra los errores de forma controlada
    @PostMapping("/gestion-habitaciones/eliminar/{id}")
    public String eliminarHabitacion(@PathVariable int id, RedirectAttributes redirectAttributes) {
        try {
            habitacionService.eliminarHabitacion(id);
            redirectAttributes.addFlashAttribute("mensaje", "Habitación eliminada correctamente");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/gestion-habitaciones";
    }

    // Catálogo con filtros, disponibilidad y ordenación
    @GetMapping("/catalogo")
    public String catalogo(
            @RequestParam(required = false) Integer hotelId,
            @RequestParam(required = false) String tipo,
            @RequestParam(required = false) Integer capacidad,
            @RequestParam(required = false) Double precioMin,
            @RequestParam(required = false) Double precioMax,
            @RequestParam(required = false) String orden,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fechaEntrada,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fechaSalida,
            Model model, HttpServletRequest request, HttpServletResponse response) {
        // Recuperamos el orden guardado en una cookie
        if (orden == null || orden.isBlank()) {
            if (request.getCookies() != null) {
                for (Cookie cookie : request.getCookies()) {
                    if ("ordenCatalogo".equals(cookie.getName())) {
                        orden = cookie.getValue();
                    }
                }
            }
        } else if ("asc".equals(orden) || "desc".equals(orden)) {
            Cookie cookie = new Cookie("ordenCatalogo", orden);
            cookie.setMaxAge(60 * 60 * 24 * 30);
            cookie.setPath("/");
            cookie.setHttpOnly(true);
            response.addCookie(cookie);
        }
        List<Habitacion> disponibles = new ArrayList<>();
        // Guardamos los filtros para mostrarlos en el formulario
        model.addAttribute("hoteles", hotelService.listarHoteles());
        model.addAttribute("hotelId", hotelId);
        model.addAttribute("tipo", tipo);
        model.addAttribute("capacidad", capacidad);
        model.addAttribute("precioMin", precioMin);
        model.addAttribute("precioMax", precioMax);
        model.addAttribute("orden", orden);
        model.addAttribute("fechaEntrada", fechaEntrada);
        model.addAttribute("fechaSalida", fechaSalida);
        // Validamos la capacidad
        if (capacidad != null && capacidad < 1) {
            model.addAttribute("error",
                    "El número de huéspedes debe ser mayor que cero");
        }
        // Validamos los precios
        else if ((precioMin != null && precioMin < 0)
                || (precioMax != null && precioMax < 0)) {
            model.addAttribute("error",
                    "Los precios no pueden ser negativos");
        }
        else if (precioMin != null && precioMax != null
                && precioMin > precioMax) {
            model.addAttribute("error",
                    "El precio mínimo no puede superar al máximo");
        }
        // Validamos que se introduzcan ambas fechas
        else if ((fechaEntrada == null) != (fechaSalida == null)) {
            model.addAttribute("error",
                    "Debes introducir la fecha de entrada y de salida");
        }
        // Validamos las fechas
        else if (fechaEntrada != null
                && fechaEntrada.isBefore(LocalDate.now())) {
            model.addAttribute("error",
                    "La fecha de entrada no puede ser anterior a hoy");
        }
        else if (fechaEntrada != null
                && !fechaSalida.isAfter(fechaEntrada)) {
            model.addAttribute("error",
                    "La fecha de salida debe ser posterior a la entrada");
        }
        // Si hay errores, no realizamos la búsqueda
        if (model.containsAttribute("error")) {
            model.addAttribute("habitaciones", disponibles);
            return "catalogo";
        }
        // Buscamos habitaciones que cumplan todos los filtros
        for (Habitacion habitacion :
                habitacionService.listarHabitaciones()) {
            // Solo habitaciones y hoteles activos
            if (!habitacion.isEstado()
                    || habitacion.getHotel() == null
                    || !habitacion.getHotel().isEstado()) {
                continue;
            }
            // Filtro por hotel
            if (hotelId != null
                    && habitacion.getHotel().getId() != hotelId) {
                continue;
            }
            // Filtro por tipo
            if (tipo != null && !tipo.isBlank()
                    && !habitacion.getTipo().equalsIgnoreCase(tipo)) {
                continue;
            }
            // Filtro por capacidad mínima
            if (capacidad != null
                    && habitacion.getCapacidadMaxima() < capacidad) {
                continue;
            }
            // Filtro por precio mínimo
            if (precioMin != null
                    && habitacion.getPrecioPorNoche() < precioMin) {
                continue;
            }
            // Filtro por precio máximo
            if (precioMax != null
                    && habitacion.getPrecioPorNoche() > precioMax) {
                continue;
            }
            // Disponibilidad según las reservas existentes
            if (fechaEntrada != null
                    && !reservaService.habitacionDisponible(
                            habitacion.getId(),
                            fechaEntrada,
                            fechaSalida)) {
                continue;
            }
            disponibles.add(habitacion);
        }
        // Ordenar habitaciones por precio
        if ("asc".equals(orden)) {
            disponibles.sort(
                    (a, b) -> Double.compare(
                            a.getPrecioPorNoche(),
                            b.getPrecioPorNoche()));
        } else if ("desc".equals(orden)) {
            disponibles.sort(
                    (a, b) -> Double.compare(
                            b.getPrecioPorNoche(),
                            a.getPrecioPorNoche()));
        }
        model.addAttribute("habitaciones", disponibles);
        return "catalogo";
    }

    // Muestra el formulario de reserva
    @GetMapping("/reservas/nueva/{id}")
    public String nuevaReserva(
            @PathVariable int id,
            Authentication authentication,
            Model model) {
        exigirCliente(authentication);
        Habitacion habitacion =
                habitacionService.buscarHabitacion(id);
        if (habitacion == null
                || !habitacion.isEstado()
                || habitacion.getHotel() == null
                || !habitacion.getHotel().isEstado()) {
            return "redirect:/catalogo";
        }
        model.addAttribute("habitacion", habitacion);
        return "reservar";
    }

    // Guarda una reserva del usuario autenticado
    @PostMapping("/reservas/guardar")
    public String guardarReserva(
            @RequestParam int habitacionId,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fechaEntrada,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fechaSalida,
            @RequestParam int numeroHuespedes,
            Principal principal,
            Authentication authentication,
            Model model, HttpSession session) {
        exigirCliente(authentication);
        Habitacion habitacion =
                habitacionService.buscarHabitacion(habitacionId);
        if (habitacion == null) {
            return "redirect:/catalogo";
        }
        try {
            Reserva reserva = new Reserva();
            reserva.setCliente(
                    usuarioService.buscarPorCorreo(principal.getName()));
            reserva.setHabitacion(habitacion);
            reserva.setFechaEntrada(fechaEntrada);
            reserva.setFechaSalida(fechaSalida);
            reserva.setNumeroHuespedes(numeroHuespedes);
            // Guardamos temporalmente la solicitud en la sesión antes de confirmarla
            if (fechaEntrada == null || fechaSalida == null || fechaEntrada.isBefore(LocalDate.now())
                    || !fechaSalida.isAfter(fechaEntrada) || numeroHuespedes < 1
                    || numeroHuespedes > habitacion.getCapacidadMaxima()
                    || !habitacion.isEstado() || habitacion.getHotel() == null
                    || !habitacion.getHotel().isEstado()) {
                throw new IllegalArgumentException("Comprueba las fechas, huéspedes y disponibilidad de la habitación");
            }
            if (!reservaService.habitacionDisponible(habitacionId, fechaEntrada, fechaSalida)) {
                throw new IllegalArgumentException("La habitación no está disponible para esas fechas");
            }
            session.setAttribute("reservaPendiente", reserva);
            return "redirect:/reservas/confirmar";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("habitacion", habitacion);
            return "reservar";
        }
    }

    // Muestra los datos de la reserva guardada temporalmente en sesión
    @GetMapping("/reservas/confirmar")
    public String confirmarReserva(HttpSession session, Authentication authentication, Model model) {
        exigirCliente(authentication);
        Reserva reserva = (Reserva) session.getAttribute("reservaPendiente");
        if (reserva == null || !reserva.getCliente().getCorreoElectronico().equalsIgnoreCase(authentication.getName())) {
            return "redirect:/catalogo";
        }
        model.addAttribute("reserva", reserva);
        return "confirmar-reserva";
    }

    // Confirma la reserva y elimina los datos temporales de la sesión
    @PostMapping("/reservas/confirmar")
    public String finalizarReserva(HttpSession session, Authentication authentication, Model model) {
        exigirCliente(authentication);
        Reserva reserva = (Reserva) session.getAttribute("reservaPendiente");
        if (reserva == null || !reserva.getCliente().getCorreoElectronico().equalsIgnoreCase(authentication.getName())) {
            return "redirect:/catalogo";
        }
        try {
            reservaService.guardarReserva(reserva);
            session.removeAttribute("reservaPendiente");
            return "redirect:/perfil";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("reserva", reserva);
            return "confirmar-reserva";
        }
    }

    // Gestión de reservas con filtros
    @GetMapping("/admin/reservas")
    public String gestionReservas(
            @RequestParam(required = false) Integer hotelId,
            @RequestParam(required = false) Integer habitacionId,
            @RequestParam(required = false) String cliente,
            @RequestParam(required = false) String estado,
            Model model) {
        List<Reserva> resultado = new ArrayList<>();
        for (Reserva reserva : reservaService.listarReservas()) {
            // Filtrar por hotel
            if (hotelId != null
                    && reserva.getHabitacion().getHotel().getId() != hotelId) {
                continue;
            }
            // Filtrar por habitación
            if (habitacionId != null
                    && reserva.getHabitacion().getId() != habitacionId) {
                continue;
            }
            // Filtrar por correo del cliente
            if (cliente != null && !cliente.isBlank()
                    && !reserva.getCliente().getCorreoElectronico()
                            .toLowerCase()
                            .contains(cliente.trim().toLowerCase())) {
                continue;
            }
            // Filtrar por estado
            if (estado != null && !estado.isBlank()
                    && !reserva.getEstado().equalsIgnoreCase(estado)) {
                continue;
            }
            resultado.add(reserva);
        }
        model.addAttribute("reservas", resultado);
        model.addAttribute("hoteles", hotelService.listarHoteles());
        model.addAttribute("habitaciones", habitacionService.listarHabitaciones());
        // Conservar los filtros seleccionados
        model.addAttribute("hotelId", hotelId);
        model.addAttribute("habitacionId", habitacionId);
        model.addAttribute("cliente", cliente);
        model.addAttribute("estado", estado);
        return "gestion-reservas";
    }

    // Permite al administrador cambiar el estado de una reserva
    @PostMapping("/admin/reservas/estado")
    public String cambiarEstadoReserva(
            @RequestParam int id,
            @RequestParam String estado,
            RedirectAttributes redirectAttributes) {
        try {
            reservaService.cambiarEstado(id, estado);
            redirectAttributes.addFlashAttribute(
                    "mensaje", "Estado actualizado correctamente");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute(
                    "error", e.getMessage());
        }
        return "redirect:/admin/reservas";
    }
    // Comprueba que la reserva la realice un cliente
    private void exigirCliente(Authentication authentication) {
        if (authentication == null || authentication.getAuthorities().stream().noneMatch(a -> "ROLE_CLIENTE".equals(a.getAuthority()))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Solo los clientes pueden realizar reservas");
        }
    }

    // Muestra los usuarios registrados al administrador
    @GetMapping("/admin/usuarios")
    public String gestionUsuarios(Model model) {
        model.addAttribute("usuarios", usuarioService.listarUsuarios());
        return "gestion-usuarios";
    }

    // Activa una cuenta desactivada
    @PostMapping("/admin/activar-usuario")
    public String activarUsuario(@RequestParam String correo, RedirectAttributes redirectAttributes) {
        try {
            usuarioService.activarUsuario(correo);
            redirectAttributes.addFlashAttribute("mensaje", "Usuario activado correctamente");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/usuarios";
    }

    // Muestra los detalles de una habitación
    @GetMapping("/catalogo/habitacion/{id}")
    public String detalleHabitacion(@PathVariable int id, Model model) {
        Habitacion habitacion = habitacionService.buscarHabitacion(id);
        if (habitacion == null || !habitacion.isEstado() || habitacion.getHotel() == null || !habitacion.getHotel().isEstado()) {
            return "redirect:/catalogo";
        }
        model.addAttribute("habitacion", habitacion);
        return "detalle-habitacion";
    }

}