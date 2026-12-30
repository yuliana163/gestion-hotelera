package com.example.gestionhostelera.models;

import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "reservas")
public class Reserva {

    // Datos de la reserva
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    int id;
    @ManyToOne(optional = false)
    @JoinColumn(name = "cliente_id", nullable = false)
    Usuario cliente;
    @ManyToOne(optional = false)
    @JoinColumn(name = "habitacion_id", nullable = false)
    Habitacion habitacion;
    LocalDate fechaEntrada;
    LocalDate fechaSalida;
    int numeroHuespedes;
    LocalDate fechaCreacion;
    double precioPorNoche;
    double importeTotal;
    String estado;

    // Constructor vacío
    public Reserva() {
    }

    // Constructor con todos los datos de la reserva
    public Reserva(int id, Usuario cliente, Habitacion habitacion,
                   LocalDate fechaEntrada, LocalDate fechaSalida,
                   int numeroHuespedes, LocalDate fechaCreacion,
                   double precioPorNoche, double importeTotal, String estado) {
        this.id = id;
        this.cliente = cliente;
        this.habitacion = habitacion;
        this.fechaEntrada = fechaEntrada;
        this.fechaSalida = fechaSalida;
        this.numeroHuespedes = numeroHuespedes;
        this.fechaCreacion = fechaCreacion;
        this.precioPorNoche = precioPorNoche;
        this.importeTotal = importeTotal;
        this.estado = estado;
    }

    // Getters y setters de Reserva
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Usuario getCliente() {
        return cliente;
    }

    public void setCliente(Usuario cliente) {
        this.cliente = cliente;
    }

    public Habitacion getHabitacion() {
        return habitacion;
    }

    public void setHabitacion(Habitacion habitacion) {
        this.habitacion = habitacion;
    }

    public LocalDate getFechaEntrada() {
        return fechaEntrada;
    }

    public void setFechaEntrada(LocalDate fechaEntrada) {
        this.fechaEntrada = fechaEntrada;
    }

    public LocalDate getFechaSalida() {
        return fechaSalida;
    }

    public void setFechaSalida(LocalDate fechaSalida) {
        this.fechaSalida = fechaSalida;
    }

    public int getNumeroHuespedes() {
        return numeroHuespedes;
    }

    public void setNumeroHuespedes(int numeroHuespedes) {
        this.numeroHuespedes = numeroHuespedes;
    }

    public LocalDate getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(LocalDate fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public double getPrecioPorNoche() {
        return precioPorNoche;
    }

    public void setPrecioPorNoche(double precioPorNoche) {
        this.precioPorNoche = precioPorNoche;
    }

    public double getImporteTotal() {
        return importeTotal;
    }

    public void setImporteTotal(double importeTotal) {
        this.importeTotal = importeTotal;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }
}
