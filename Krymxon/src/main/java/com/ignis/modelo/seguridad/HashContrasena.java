package com.ignis.modelo.seguridad;

import org.mindrot.jbcrypt.BCrypt;

/**
 * Utilidad para generar y verificar hashes BCrypt de contrasenas.
 * Nunca almacena la contrasena en texto plano.
 *
 * Soporte de primer arranque: si el hash almacenado empieza por "PLAINTEXT:"
 * se compara directamente con el texto plano (para migraciones o primer setup).
 * En ese caso el servicio de autenticacion debe encargarse de actualizar el hash.
 */
public final class HashContrasena {

    private static final int RONDAS = 12;

    /** Prefijo especial para contrasenas en texto plano pendientes de hashear. */
    public static final String PREFIJO_PLAINTEXT = "PLAINTEXT:";

    private HashContrasena() {}

    /** Genera el hash BCrypt de una contrasena en texto plano. */
    public static String hashear(String contrasenaPlana) {
        return BCrypt.hashpw(contrasenaPlana, BCrypt.gensalt(RONDAS));
    }

    /**
     * Verifica que una contrasena en texto plano coincida con su hash almacenado.
     * Si el hash comienza con "PLAINTEXT:" se hace comparacion directa
     * (util para primer arranque / migraciones).
     *
     * @return true si coincide; false en caso contrario
     */
    public static boolean verificar(String contrasenaPlana, String hashAlmacenado) {
        if (contrasenaPlana == null || hashAlmacenado == null) return false;

        // Modo primer arranque: contrasena sin hashear aun
        if (hashAlmacenado.startsWith(PREFIJO_PLAINTEXT)) {
            String plain = hashAlmacenado.substring(PREFIJO_PLAINTEXT.length());
            return plain.equals(contrasenaPlana);
        }

        try {
            return BCrypt.checkpw(contrasenaPlana, hashAlmacenado);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    /**
     * Devuelve true si el hash almacenado es texto plano sin hashear todavia.
     * Permite al servicio de autenticacion actualizarlo tras el primer login.
     */
    public static boolean esPlaintext(String hashAlmacenado) {
        return hashAlmacenado != null && hashAlmacenado.startsWith(PREFIJO_PLAINTEXT);
    }
}
