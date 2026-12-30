package com.example.gestionhostelera.models;

import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "usuarios")
public class Usuario {

    // Datos del usuario
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    int id;
    String nombre;
    @Column(nullable = false, unique = true)
    String correoElectronico;
    @Column(nullable = false)
    String contrasena;
    LocalDate fechaRegistro;
    boolean estado;
    String rol;

    // Constructor vacío
    public Usuario() {
    }

    // Constructor con todos los datos del usuario
    public Usuario(int id, String nombre, String correoElectronico,
                   String contrasena, LocalDate fechaRegistro,
                   boolean estado, String rol) {
        this.id = id;
        this.nombre = nombre;
        this.correoElectronico = correoElectronico;
        this.contrasena = contrasena;
        this.fechaRegistro = fechaRegistro;
        this.estado = estado;
        this.rol = rol;
    }

    // Constructor utilizado en UsuarioService
    public Usuario(String correo, String nombre, String rol) {
        this.correoElectronico = correo;
        this.nombre = nombre;
        this.rol = rol;
        this.fechaRegistro = LocalDate.now();
        this.estado = true;
    }

    // Getters y setters de Usuario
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

    public String getCorreoElectronico() {
        return correoElectronico;
    }

    public void setCorreoElectronico(String correoElectronico) {
        this.correoElectronico = correoElectronico;
    }

    @com.fasterxml.jackson.annotation.JsonIgnore
    public String getContrasena() {
        return contrasena;
    }

    public void setContrasena(String contrasena) {
        this.contrasena = contrasena;
    }

    public LocalDate getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(LocalDate fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }

    public boolean isEstado() {
        return estado;
    }

    public void setEstado(boolean estado) {
        this.estado = estado;
    }

    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        this.rol = rol;
    }
}
