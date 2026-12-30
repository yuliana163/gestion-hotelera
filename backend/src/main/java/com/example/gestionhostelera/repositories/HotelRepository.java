package com.example.gestionhostelera.repositories;

import com.example.gestionhostelera.models.Hotel;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HotelRepository extends JpaRepository<Hotel, Integer> {
}
