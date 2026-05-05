package com.ignis.modelo.entidades;

import com.ignis.modelo.enumeraciones.FormaPago;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

@Getter
@Setter
public class Venta {

    private int id;
    private int idVehiculo;
    private int idCliente;
    private int idEmpleado;       

    private Vehiculo vehiculo;    
    private Usuario  cliente;     
    private Usuario  empleado;    

    private BigDecimal precioFinal;
    private FormaPago  formaPago;
    private LocalDateTime fechaVenta;
    private String estado;        

    public Venta() {
        this.estado = "Pendiente";
    }

    // Descripcion de la venta para mostrar en tablas
    public String getResumen() {
        String v = vehiculo != null ? vehiculo.getResumen() : "Vehiculo #" + idVehiculo;
        String c = cliente  != null ? cliente.getNombreCompleto() : "Cliente #" + idCliente;
        return v + " → " + c;
    }

    public String getPrecioFormateado() {
        return precioFinal != null ? String.format("%,.0f €", precioFinal) : "-";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Venta v)) return false;
        return id == v.id;
    }

    @Override
    public int hashCode() { return Objects.hash(id); }

    @Override
    public String toString() {
        return "Venta{id=" + id + ", " + getResumen() + ", " + getPrecioFormateado() + ", " + estado + "}";
    }
}
