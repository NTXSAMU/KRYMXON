package com.ignis.modelo.entidades;

import com.ignis.modelo.enumeraciones.Disponibilidad;
import com.ignis.modelo.enumeraciones.TipoCombustible;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas unitarias para la entidad Vehiculo.
 * Verifica: métodos de formateo, lógica de negocio, estado de disponibilidad.
 */
@DisplayName("Vehiculo — Pruebas de entidad")
class VehiculoTest {

    private Vehiculo vehiculo;

    @BeforeEach
    void setUp() {
        vehiculo = new Vehiculo();
        vehiculo.setId(1);
        vehiculo.setMatricula("1234ABC");
        vehiculo.setMarca("Ferrari");
        vehiculo.setModelo("488 GTB");
        vehiculo.setAnio(2022);
        vehiculo.setColor("Rojo Rosso");
        vehiculo.setKilometros(5000);
        vehiculo.setPotenciaCv(670);
        vehiculo.setAceleracion(3.0);
        vehiculo.setPrecio(new BigDecimal("285000.00"));
        vehiculo.setEstado("Seminuevo");
        vehiculo.setDisponibilidad(Disponibilidad.DISPONIBLE);
        vehiculo.setTipoCombustible(TipoCombustible.GASOLINA);
        vehiculo.setDestacado(true);
    }

    // ── getResumen() 

    @Test
    @DisplayName("getResumen() retorna 'Marca Modelo Año'")
    void testGetResumen() {
        assertEquals("Ferrari 488 GTB 2022", vehiculo.getResumen());
    }

    // ── getPrecioFormateado()

    @Test
    @DisplayName("getPrecioFormateado() formatea el precio con separador de miles y símbolo €")
    void testGetPrecioFormateado() {
        String precio = vehiculo.getPrecioFormateado();
        assertTrue(precio.contains("285"), "Debe contener el valor del precio");
        assertTrue(precio.contains("€"),   "Debe incluir el símbolo euro");
    }

    @Test
    @DisplayName("getPrecioFormateado() retorna '—' cuando el precio es nulo")
    void testGetPrecioFormateadoNulo() {
        vehiculo.setPrecio(null);
        assertEquals("—", vehiculo.getPrecioFormateado());
    }

    // ── getKilometrosFormateados() 

    @Test
    @DisplayName("getKilometrosFormateados() incluye el valor y 'km'")
    void testGetKilometrosFormateados() {
        String km = vehiculo.getKilometrosFormateados();
        assertNotNull(km);
        assertTrue(km.contains("km"), "Debe incluir la unidad 'km'");
    }

    @Test
    @DisplayName("getKilometrosFormateados() muestra '0 km' cuando no tiene kilómetros")
    void testGetKilometrosFormateadosCero() {
        vehiculo.setKilometros(0);
        String km = vehiculo.getKilometrosFormateados();
        assertTrue(km.contains("0"));
    }

    // ── estaDisponible()

    @Test
    @DisplayName("estaDisponible() devuelve true cuando disponibilidad es DISPONIBLE")
    void testEstaDisponibleTrue() {
        vehiculo.setDisponibilidad(Disponibilidad.DISPONIBLE);
        assertTrue(vehiculo.estaDisponible());
    }

    @Test
    @DisplayName("estaDisponible() devuelve false cuando el vehículo está Reservado")
    void testEstaDisponibleReservado() {
        vehiculo.setDisponibilidad(Disponibilidad.RESERVADO);
        assertFalse(vehiculo.estaDisponible());
    }

    @Test
    @DisplayName("estaDisponible() devuelve false cuando el vehículo está Vendido")
    void testEstaDisponibleVendido() {
        vehiculo.setDisponibilidad(Disponibilidad.VENDIDO);
        assertFalse(vehiculo.estaDisponible());
    }

    @Test
    @DisplayName("estaDisponible() devuelve false cuando disponibilidad es nula")
    void testEstaDisponibleNull() {
        vehiculo.setDisponibilidad(null);
        assertFalse(vehiculo.estaDisponible());
    }

    // ── Constructor por defecto 

    @Test
    @DisplayName("Constructor por defecto inicializa km=0, puertas=2 y disponibilidad=DISPONIBLE")
    void testConstructorPorDefecto() {
        Vehiculo nuevo = new Vehiculo();
        assertEquals(0, nuevo.getKilometros());
        assertEquals(2, nuevo.getNumPuertas());
        assertEquals(Disponibilidad.DISPONIBLE, nuevo.getDisponibilidad());
    }

    // ── Campos básicos

    @Test
    @DisplayName("Los getters y setters funcionan correctamente")
    void testGettersSetters() {
        assertEquals(1,           vehiculo.getId());
        assertEquals("1234ABC",   vehiculo.getMatricula());
        assertEquals("Ferrari",   vehiculo.getMarca());
        assertEquals("488 GTB",   vehiculo.getModelo());
        assertEquals(2022,        vehiculo.getAnio());
        assertEquals(670,         vehiculo.getPotenciaCv());
        assertEquals(3.0,         vehiculo.getAceleracion(), 0.001);
        assertTrue(vehiculo.isDestacado());
    }
}
