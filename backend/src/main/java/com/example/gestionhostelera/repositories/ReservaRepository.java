package com.example.gestionhostelera.repositories;

import com.example.gestionhostelera.models.Reserva;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReservaRepository extends JpaRepository<Reserva, Integer> {
}
