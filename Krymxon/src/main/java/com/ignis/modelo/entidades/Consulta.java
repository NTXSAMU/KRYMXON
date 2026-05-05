package com.ignis.modelo.entidades;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.Objects;

// Entidad que representa una consulta enviada por un cliente. Mapeada a la tabla 'Consultas'.
@Getter
@Setter
public class Consulta {

    private int id;
    private Integer idVehiculo;   // Nullable: consulta general sin vehiculo concreto
    private String nombre;
    private String email;
    private String telefono;
    private String mensaje;
    private LocalDateTime fechaConsulta;
    private boolean respondida;

    private Vehiculo vehiculo;    // Solo si se hace JOIN

    public Consulta() {
        this.respondida = false;
    }

    // Resumen del asunto para mostrar en tablas
    public String getAsunto() {
        if (vehiculo != null) return "Consulta sobre " + vehiculo.getResumen();
        if (idVehiculo != null) return "Consulta vehiculo #" + idVehiculo;
        return "Consulta general";
    }

    // Fragmento del mensaje (primeros 80 caracteres)
    public String getMensajeCorto() {
        if (mensaje == null) return "";
        return mensaje.length() > 80 ? mensaje.substring(0, 80) + "…" : mensaje;
    }

    public String getEstadoTexto() {
        return respondida ? "Respondida" : "Pendiente";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Consulta c)) return false;
        return id == c.id;
    }

    @Override
    public int hashCode() { return Objects.hash(id); }

    @Override
    public String toString() {
        return "Consulta{id=" + id + ", de=" + nombre + " <" + email + ">, "
               + getAsunto() + ", " + getEstadoTexto() + "}";
    }
}
