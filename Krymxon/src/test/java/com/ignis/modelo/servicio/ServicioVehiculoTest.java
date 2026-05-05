package com.ignis.modelo.servicio;

import com.ignis.modelo.entidades.Vehiculo;
import com.ignis.modelo.enumeraciones.Disponibilidad;
import com.ignis.modelo.enumeraciones.TipoCombustible;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas de la lógica de negocio en ServicioVehiculo (validaciones sin BD).
 */
@DisplayName("ServicioVehiculo — Pruebas de validación de negocio")
class ServicioVehiculoTest {

    // Accedemos a la lógica de validación a través de un vehículo correcto
    // y uno inválido, verificando que guardar() lanza las excepciones esperadas.

    private Vehiculo vehiculoValido() {
        Vehiculo v = new Vehiculo();
        v.setMarca("Ferrari");
        v.setModelo("488 GTB");
        v.setAnio(2022);
        v.setColor("Rojo");
        v.setPrecio(new BigDecimal("285000"));
        v.setTipoCombustible(TipoCombustible.GASOLINA);
        v.setDisponibilidad(Disponibilidad.DISPONIBLE);
        return v;
    }

    @Test
    @DisplayName("Un vehículo bien formado cumple todas las restricciones de validación")
    void testVehiculoValidoCumpleRestricciones() {
        Vehiculo v = vehiculoValido();
        assertAll("Vehículo válido",
            () -> assertNotNull(v.getMarca(),  "Marca no debe ser nula"),
            () -> assertNotNull(v.getModelo(), "Modelo no debe ser nulo"),
            () -> assertTrue(v.getAnio() >= 1990 && v.getAnio() <= 2030, "Año en rango"),
            () -> assertTrue(v.getPrecio().compareTo(BigDecimal.ZERO) > 0, "Precio positivo")
        );
    }

    @Test
    @DisplayName("guardar() lanza IllegalArgumentException si la marca está vacía")
    void testGuardarSinMarcaLanzaExcepcion() {
        ServicioVehiculo servicio = new ServicioVehiculo();
        Vehiculo v = vehiculoValido();
        v.setMarca("");
        assertThrows(IllegalArgumentException.class, () -> servicio.guardar(v));
    }

    @Test
    @DisplayName("guardar() lanza IllegalArgumentException si el modelo está vacío")
    void testGuardarSinModeloLanzaExcepcion() {
        ServicioVehiculo servicio = new ServicioVehiculo();
        Vehiculo v = vehiculoValido();
        v.setModelo("   ");
        assertThrows(IllegalArgumentException.class, () -> servicio.guardar(v));
    }

    @Test
    @DisplayName("guardar() lanza IllegalArgumentException si el año es menor que 1990")
    void testGuardarAnioMenorLanzaExcepcion() {
        ServicioVehiculo servicio = new ServicioVehiculo();
        Vehiculo v = vehiculoValido();
        v.setAnio(1985);
        assertThrows(IllegalArgumentException.class, () -> servicio.guardar(v));
    }

    @Test
    @DisplayName("guardar() lanza IllegalArgumentException si el año es mayor que 2030")
    void testGuardarAnioMayorLanzaExcepcion() {
        ServicioVehiculo servicio = new ServicioVehiculo();
        Vehiculo v = vehiculoValido();
        v.setAnio(2035);
        assertThrows(IllegalArgumentException.class, () -> servicio.guardar(v));
    }

    @Test
    @DisplayName("guardar() lanza IllegalArgumentException si el precio es cero")
    void testGuardarPrecioCeroLanzaExcepcion() {
        ServicioVehiculo servicio = new ServicioVehiculo();
        Vehiculo v = vehiculoValido();
        v.setPrecio(BigDecimal.ZERO);
        assertThrows(IllegalArgumentException.class, () -> servicio.guardar(v));
    }

    @Test
    @DisplayName("guardar() lanza IllegalArgumentException si el precio es negativo")
    void testGuardarPrecioNegativoLanzaExcepcion() {
        ServicioVehiculo servicio = new ServicioVehiculo();
        Vehiculo v = vehiculoValido();
        v.setPrecio(new BigDecimal("-1000"));
        assertThrows(IllegalArgumentException.class, () -> servicio.guardar(v));
    }

    @Test
    @DisplayName("guardar() lanza IllegalArgumentException si el precio es nulo")
    void testGuardarPrecioNuloLanzaExcepcion() {
        ServicioVehiculo servicio = new ServicioVehiculo();
        Vehiculo v = vehiculoValido();
        v.setPrecio(null);
        assertThrows(IllegalArgumentException.class, () -> servicio.guardar(v));
    }
}
