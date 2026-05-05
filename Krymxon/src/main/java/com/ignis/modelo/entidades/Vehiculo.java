package com.ignis.modelo.entidades;

import com.ignis.modelo.enumeraciones.Disponibilidad;
import com.ignis.modelo.enumeraciones.TipoCombustible;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

// Entidad que representa un vehiculo del catalogo IGNIS. Mapeada a la tabla 'Vehiculos'.
@Getter
@Setter
public class Vehiculo {

    private int id;
    private String matricula;
    private String marca;
    private String modelo;
    private int anio;
    private String color;
    private int kilometros;
    private int numPuertas;
    private TipoCombustible tipoCombustible;
    private String traccion;          // Delantera / Trasera / 4x4
    private int potenciaCv;
    private double aceleracion;       // 0-100 km/h en segundos
    private BigDecimal precio;
    private String estado;            // Nuevo / Seminuevo / Ocasion
    private Disponibilidad disponibilidad;
    private String descripcion;
    private String imagenUrl;
    private boolean destacado;
    private LocalDateTime fechaEntrada;

    public Vehiculo() {
        this.disponibilidad = Disponibilidad.DISPONIBLE;
        this.kilometros = 0;
        this.numPuertas = 2;
    }

    // Descripcion resumida para mostrar en tablas
    public String getResumen() {
        return marca + " " + modelo + " " + anio;
    }

    // Precio formateado con separador de miles y simbolo euro
    public String getPrecioFormateado() {
        if (precio == null) return "-";
        return String.format("%,.0f €", precio);
    }

    // Kilometraje formateado
    public String getKilometrosFormateados() {
        return String.format("%,d km", kilometros);
    }

    // Indica si el vehiculo puede ser vendido
    public boolean estaDisponible() {
        return Disponibilidad.DISPONIBLE.equals(disponibilidad);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Vehiculo v)) return false;
        return id == v.id;
    }

    @Override
    public int hashCode() { return Objects.hash(id); }

    @Override
    public String toString() {
        return id + " - " + getResumen() + " | " + getPrecioFormateado()
               + " | " + (disponibilidad != null ? disponibilidad : "");
    }
}
