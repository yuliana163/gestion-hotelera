package com.example.gestionhostelera.repositories;

import com.example.gestionhostelera.models.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {
    Optional<Usuario> findByCorreoElectronicoIgnoreCase(String correo);
}
