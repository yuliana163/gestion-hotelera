
package com.example.gestionhostelera.models;

import jakarta.persistence.*;

@Entity
@Table(name = "hoteles")
public class Hotel {

    // Datos del hotel
    @Id
    int id;
    String nombre;
    String ubicacion;
    int categoria;
    boolean estado;

    // Constructor vacío
    public Hotel() {
    }

    // Constructor con todos los datos del hotel
    public Hotel(int id, String nombre, String ubicacion, int categoria, boolean estado) {
        this.id = id;
        this.nombre = nombre;
        this.ubicacion = ubicacion;
        this.categoria = categoria;
        this.estado = estado;
    }

    // Getters y setters de Hotel
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getUbicacion() {
        return ubicacion;
    }

    public void setUbicacion(String ubicacion) {
        this.ubicacion = ubicacion;
    }

    public int getCategoria() {
        return categoria;
    }

    public void setCategoria(int categoria) {
        this.categoria = categoria;
    }

    public boolean isEstado() {
        return estado;
    }

    public void setEstado(boolean estado) {
        this.estado = estado;
    }
}
