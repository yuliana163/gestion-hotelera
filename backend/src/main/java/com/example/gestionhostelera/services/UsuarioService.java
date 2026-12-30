package com.example.gestionhostelera.services;

import java.util.List;
import com.example.gestionhostelera.models.Usuario;
import org.springframework.stereotype.Service;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import com.example.gestionhostelera.repositories.UsuarioRepository;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioService implements UserDetailsService {
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder encoder;

    public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder encoder) {
        this.usuarioRepository = usuarioRepository;
        this.encoder = encoder;
    }

    // Spring Security consulta las credenciales guardadas en la base de datos.
    @Override
    public UserDetails loadUserByUsername(String correo) {
        Usuario usuario = buscarPorCorreo(correo);
        if (usuario == null) {
            throw new UsernameNotFoundException("El usuario no existe");
        }
        return User.withUsername(usuario.getCorreoElectronico())
                .password(usuario.getContrasena())
                .roles(usuario.getRol())
                .disabled(!usuario.isEstado())
                .build();
    }

    // El administrador inicial se crea una sola vez.
    @Transactional
    public void crearAdministradorInicial(String correo, String password) {
        if (usuarioRepository.count() != 0) return;
        crearUsuario("Administrador", correo, password, "ADMIN");
    }

    // Devuelve todos los usuarios
    public List<Usuario> listarUsuarios() {
        return usuarioRepository.findAll();
    }

    // Registra un nuevo cliente
    @Transactional
    public synchronized void registrar(String nombre, String correo, String password, String confirmacion) {
        if (nombre == null || nombre.isBlank() || correo == null || correo.isBlank()
                || password == null || password.isBlank() || confirmacion == null || confirmacion.isBlank()) {
            throw new IllegalArgumentException("Completa todos los campos");
        }
        correo = correo.trim().toLowerCase();
        if (!correo.contains("@")) {
            throw new IllegalArgumentException("Correo incorrecto");
        }
        if (!password.equals(confirmacion)) {
            throw new IllegalArgumentException("Las contraseñas no coinciden");
        }
        if (buscarPorCorreo(correo) != null) {
            throw new IllegalArgumentException("El correo ya está registrado");
        }
        Usuario usuario = new Usuario(correo, nombre.trim(), "CLIENTE");
        usuario.setContrasena(encoder.encode(password));
        usuarioRepository.save(usuario);
    }

    // Permite crear administradores
    @Transactional
    public synchronized void crearUsuario(String nombre, String correo, String password, String rol) {
        if (nombre == null || nombre.isBlank() || correo == null || correo.isBlank()
                || password == null || password.isBlank()) {
            throw new IllegalArgumentException("Completa todos los campos");
        }
        correo = correo.trim().toLowerCase();
        if (!correo.contains("@")) {
            throw new IllegalArgumentException("Correo incorrecto");
        }
        if (buscarPorCorreo(correo) != null) {
            throw new IllegalArgumentException("El correo ya está registrado");
        }
        if (!"ADMIN".equals(rol)) {
            throw new IllegalArgumentException("Solo se pueden crear administradores");
        }
        Usuario usuario = new Usuario(correo, nombre.trim(), "ADMIN");
        usuario.setContrasena(encoder.encode(password));
        usuarioRepository.save(usuario);
    }

    // Desactiva un usuario sin eliminar sus datos
    @Transactional
    public synchronized void desactivarUsuario(String correo) {
        desactivarUsuario(correo, null);
    }

    // Desactiva un usuario y evita que un administrador se desactive a sí mismo
    @Transactional
    public synchronized void desactivarUsuario(String correo, String correoAdministrador) {
        if (correo == null || correo.isBlank()) {
            throw new IllegalArgumentException("Debes indicar un correo");
        }
        correo = correo.trim().toLowerCase();
        Usuario usuario = buscarPorCorreo(correo);
        if (usuario == null) {
            throw new IllegalArgumentException("El usuario no existe");
        }
        if (!usuario.isEstado()) {
            throw new IllegalArgumentException("El usuario ya está desactivado");
        }
        if (correoAdministrador != null && correo.equalsIgnoreCase(correoAdministrador)) {
            throw new IllegalArgumentException("No puedes desactivar tu propia cuenta");
        }
        if ("ADMIN".equals(usuario.getRol())) {
            long administradores = listarUsuarios().stream()
                    .filter(u -> "ADMIN".equals(u.getRol()) && u.isEstado())
                    .count();
            if (administradores <= 1) {
                throw new IllegalArgumentException("No puedes desactivar al último administrador");
            }
        }
        usuario.setEstado(false);
        usuarioRepository.save(usuario);
    }

    // Activa un usuario desactivado
    @Transactional
    public synchronized void activarUsuario(String correo) {
        if (correo == null || correo.isBlank()) {
            throw new IllegalArgumentException("Debes indicar un correo");
        }
        correo = correo.trim().toLowerCase();
        Usuario usuario = buscarPorCorreo(correo);
        if (usuario == null) {
            throw new IllegalArgumentException("El usuario no existe");
        }
        if (usuario.isEstado()) {
            throw new IllegalArgumentException("El usuario ya está activo");
        }
        usuario.setEstado(true);
        usuarioRepository.save(usuario);
    }

    // Busca el perfil del usuario por correo
    public Usuario buscarPorCorreo(String correo) {
        if (correo == null) {
            return null;
        }
        return usuarioRepository.findByCorreoElectronicoIgnoreCase(correo.trim()).orElse(null);
    }
}