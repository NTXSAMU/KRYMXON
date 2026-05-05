package com.ignis.modelo.utilidades;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas unitarias para ValidadorFormularios.
 *
 * Categoría: Pruebas Funcionales — Pruebas de Unidad (JUnit 5)
 * Verifica: email, DNI, matrícula, teléfono, precio y año.
 */
@DisplayName("ValidadorFormularios — Pruebas de validación de campos")
class ValidadorFormulariosTest {



    @ParameterizedTest
    @ValueSource(strings = {
        "samuel@ignis.com",
        "daniel@ignis.com",
        "usuario.nombre+tag@dominio.org",
        "test123@empresa.es"
    })
    @DisplayName("esEmailValido() acepta emails bien formados")
    void testEmailsValidos(String email) {
        assertTrue(ValidadorFormularios.esEmailValido(email), "Debería aceptar: " + email);
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "sindominio",
        "@sinusuario.com",
        "espacios en@medio.com",
        "doble@@arroba.com",
        ""
    })
    @DisplayName("esEmailValido() rechaza emails mal formados")
    void testEmailsInvalidos(String email) {
        assertFalse(ValidadorFormularios.esEmailValido(email), "Debería rechazar: " + email);
    }

    @Test
    @DisplayName("esEmailValido() devuelve false para null")
    void testEmailNull() {
        assertFalse(ValidadorFormularios.esEmailValido(null));
    }

    // ── DNI 
    @ParameterizedTest
    @ValueSource(strings = {"11111111A", "22222222B", "33333333C", "99999999Z"})
    @DisplayName("esDniValido() acepta DNIs con formato 8 dígitos + letra")
    void testDnisValidos(String dni) {
        assertTrue(ValidadorFormularios.esDniValido(dni));
    }

    @ParameterizedTest
    @ValueSource(strings = {"1234567A", "123456789", "ABCDEFGHZ", "1111111 A", ""})
    @DisplayName("esDniValido() rechaza DNIs malformados")
    void testDnisInvalidos(String dni) {
        assertFalse(ValidadorFormularios.esDniValido(dni));
    }

    // ── Matrícula 

    @ParameterizedTest
    @ValueSource(strings = {"1234ABC", "5678DEF", "9012GHI", "0000AAA"})
    @DisplayName("esMatriculaValida() acepta matrículas españolas actuales (4 dígitos + 3 letras)")
    void testMatriculasValidas(String matricula) {
        assertTrue(ValidadorFormularios.esMatriculaValida(matricula));
    }

    @ParameterizedTest
    @ValueSource(strings = {"123ABC", "1234ab", "ABCD123", "12345ABC", ""})
    @DisplayName("esMatriculaValida() rechaza matrículas con formato incorrecto")
    void testMatriculasInvalidas(String matricula) {
        assertFalse(ValidadorFormularios.esMatriculaValida(matricula));
    }

    // ── Teléfono

    @ParameterizedTest
    @ValueSource(strings = {"600222333", "666444555", "957000001", "912345678"})
    @DisplayName("esTelefonoValido() acepta móviles y fijos españoles (9 dígitos, empieza por 6/7/8/9)")
    void testTelefonosValidos(String tel) {
        assertTrue(ValidadorFormularios.esTelefonoValido(tel));
    }

    @ParameterizedTest
    @ValueSource(strings = {"123456789", "60022233", "6002223334", "+34600222333", ""})
    @DisplayName("esTelefonoValido() rechaza teléfonos malformados")
    void testTelefonosInvalidos(String tel) {
        assertFalse(ValidadorFormularios.esTelefonoValido(tel));
    }

    // ── Precio 

    @ParameterizedTest
    @ValueSource(strings = {"285000", "1.50", "0.01", "999999.99"})
    @DisplayName("esPrecioValido() acepta precios mayores que 0")
    void testPreciosValidos(String precio) {
        assertTrue(ValidadorFormularios.esPrecioValido(precio));
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-100", "abc", "", "  "})
    @DisplayName("esPrecioValido() rechaza precios no positivos o no numéricos")
    void testPreciosInvalidos(String precio) {
        assertFalse(ValidadorFormularios.esPrecioValido(precio));
    }

    // ── Año

    @ParameterizedTest
    @ValueSource(strings = {"1990", "2022", "2026", "2030"})
    @DisplayName("esAnioValido() acepta años entre 1990 y 2030")
    void testAniosValidos(String anio) {
        assertTrue(ValidadorFormularios.esAnioValido(anio));
    }

    @ParameterizedTest
    @ValueSource(strings = {"1989", "2031", "abc", "0", ""})
    @DisplayName("esAnioValido() rechaza años fuera del rango o no numéricos")
    void testAniosInvalidos(String anio) {
        assertFalse(ValidadorFormularios.esAnioValido(anio));
    }

    // ── noEsVacio()
    @Test
    @DisplayName("noEsVacio() devuelve true para texto con contenido")
    void testNoEsVacioConContenido() {
        assertTrue(ValidadorFormularios.noEsVacio("texto"));
        assertTrue(ValidadorFormularios.noEsVacio("  texto  "));
    }

    @Test
    @DisplayName("noEsVacio() devuelve false para null, vacío o solo espacios")
    void testNoEsVacioSinContenido() {
        assertFalse(ValidadorFormularios.noEsVacio(null));
        assertFalse(ValidadorFormularios.noEsVacio(""));
        assertFalse(ValidadorFormularios.noEsVacio("   "));
    }
}
