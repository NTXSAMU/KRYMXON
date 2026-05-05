package com.ignis.modelo.seguridad;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas unitarias para el servicio de hashing de contraseñas (BCrypt).
 * Verifica: cifrado BCrypt, verificación de contraseña, migración PLAINTEXT.
 */
@DisplayName("HashContrasena — Pruebas de cifrado de contraseñas")
class HashContrasenaTest {

    // ── Pruebas de hashing 
    @Test
    @DisplayName("hashear() produce un hash BCrypt válido (empieza con $2a$)")
    void testHashProduceBcrypt() {
        String hash = HashContrasena.hashear("admin#2026!");
        assertNotNull(hash);
        assertTrue(hash.startsWith("$2a$"), "El hash debe ser BCrypt");
    }

    @Test
    @DisplayName("hashear() genera hashes distintos para la misma contraseña (salt aleatorio)")
    void testHashesDiferentesPorSalt() {
        String hash1 = HashContrasena.hashear("empleado2026#!");
        String hash2 = HashContrasena.hashear("empleado2026#!");
        assertNotEquals(hash1, hash2,
            "BCrypt usa salt aleatorio, los hashes deben ser distintos");
    }

    @Test
    @DisplayName("hashear() con contraseña nula lanza NullPointerException")
    void testHashearNulloLanzaExcepcion() {
        assertThrows(NullPointerException.class, () -> HashContrasena.hashear(null));
    }

    // ── Pruebas de verificación
    @Test
    @DisplayName("verificar() devuelve true con contraseña correcta")
    void testVerificarContrasenaCorrecta() {
        String contrasena = "admin#2026!";
        String hash = HashContrasena.hashear(contrasena);
        assertTrue(HashContrasena.verificar(contrasena, hash),
            "La verificación debe ser exitosa con la contraseña original");
    }

    @Test
    @DisplayName("verificar() devuelve false con contraseña incorrecta")
    void testVerificarContrasenaIncorrecta() {
        String hash = HashContrasena.hashear("admin#2026!");
        assertFalse(HashContrasena.verificar("contraseñaErronea", hash),
            "La verificación debe fallar con contraseña distinta");
    }

    @Test
    @DisplayName("verificar() es sensible a mayúsculas/minúsculas")
    void testVerificarSensibleMayusculas() {
        String hash = HashContrasena.hashear("Admin#2026!");
        assertFalse(HashContrasena.verificar("admin#2026!", hash),
            "BCrypt es sensible a mayúsculas/minúsculas");
    }

    @ParameterizedTest
    @ValueSource(strings = {"admin#2026!", "empleado2026#!", "Cliente#2026!", "P@$$w0rd123"})
    @DisplayName("verificar() funciona con distintas contraseñas seguras")
    void testVerificarConVariasContrasenas(String contrasena) {
        String hash = HashContrasena.hashear(contrasena);
        assertTrue(HashContrasena.verificar(contrasena, hash));
    }

    // ── Pruebas de migración PLAINTEXT 
    @Test
    @DisplayName("esPlaintext() detecta correctamente el prefijo PLAINTEXT:")
    void testEsPlaintext() {
        assertTrue(HashContrasena.esPlaintext("PLAINTEXT:admin#2026!"));
        assertFalse(HashContrasena.esPlaintext("$2a$12$hashnormal..."));
        assertFalse(HashContrasena.esPlaintext(null));
        assertFalse(HashContrasena.esPlaintext(""));
    }

    @Test
    @DisplayName("verificar() acepta contraseñas con prefijo PLAINTEXT ")
    void testVerificarPlaintextMigracion() {
        String hashPlaintext = "PLAINTEXT:admin#2026!";
        assertTrue(HashContrasena.verificar("admin#2026!", hashPlaintext),
            "Debe aceptar la contraseña plana para primer login");
        assertFalse(HashContrasena.verificar("otraContrasena", hashPlaintext),
            "Contraseña incorrecta en plaintext debe fallar");
    }
}
