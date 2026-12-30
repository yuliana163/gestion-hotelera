package com.example.gestionhostelera.models;

import jakarta.persistence.*;

@Entity
@Table(name = "habitaciones", uniqueConstraints = @UniqueConstraint(columnNames = {"hotel_id", "numero"}))
public class Habitacion {

    // Datos de la habitación
    @Id
    int id;
    int numero;
    String tipo;
    int capacidadMaxima;
    double precioPorNoche;
    String descripcion;
    boolean estado;
    @ManyToOne(optional = false)
    @JoinColumn(name = "hotel_id", nullable = false)
    Hotel hotel;

    // Constructor vacío
    public Habitacion() {
    }

    // Constructor con todos los datos de la habitación
    public Habitacion(int id, int numero, String tipo, int capacidadMaxima,
                      double precioPorNoche, String descripcion,
                      boolean estado, Hotel hotel) {
        this.id = id;
        this.numero = numero;
        this.tipo = tipo;
        this.capacidadMaxima = capacidadMaxima;
        this.precioPorNoche = precioPorNoche;
        this.descripcion = descripcion;
        this.estado = estado;
        this.hotel = hotel;
    }

    // Getters y setters de Habitacion
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getNumero() {
        return numero;
    }

    public void setNumero(int numero) {
        this.numero = numero;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public int getCapacidadMaxima() {
        return capacidadMaxima;
    }

    public void setCapacidadMaxima(int capacidadMaxima) {
        this.capacidadMaxima = capacidadMaxima;
    }

    public double getPrecioPorNoche() {
        return precioPorNoche;
    }

    public void setPrecioPorNoche(double precioPorNoche) {
        this.precioPorNoche = precioPorNoche;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public boolean isEstado() {
        return estado;
    }

    public void setEstado(boolean estado) {
        this.estado = estado;
    }

    public Hotel getHotel() {
        return hotel;
    }

    public void setHotel(Hotel hotel) {
        this.hotel = hotel;
    }
}
