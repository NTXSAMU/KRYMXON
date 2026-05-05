package com.ignis.modelo.utilidades;

import java.util.regex.Pattern;

/**
 * Utilidades de validacion de formularios para la capa vista/controlador.
 */
public final class ValidadorFormularios {

    private static final Pattern EMAIL_REGEX =
        Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern DNI_REGEX =
        Pattern.compile("^[0-9]{8}[A-Za-z]$");
    private static final Pattern MATRICULA_REGEX =
        Pattern.compile("^[0-9]{4}[A-Z]{3}$");
    private static final Pattern TELEFONO_REGEX =
        Pattern.compile("^[6789][0-9]{8}$");

    private ValidadorFormularios() {}

    public static boolean esEmailValido(String email) {
        return email != null && EMAIL_REGEX.matcher(email.trim()).matches();
    }

    public static boolean esDniValido(String dni) {
        return dni != null && DNI_REGEX.matcher(dni.trim().toUpperCase()).matches();
    }

    public static boolean esMatriculaValida(String matricula) {
        return matricula != null && MATRICULA_REGEX.matcher(matricula.trim().toUpperCase()).matches();
    }

    public static boolean esTelefonoValido(String telefono) {
        return telefono != null && TELEFONO_REGEX.matcher(telefono.trim()).matches();
    }

    public static boolean noEsVacio(String texto) {
        return texto != null && !texto.isBlank();
    }

    public static boolean esPrecioValido(String texto) {
        if (texto == null || texto.isBlank()) return false;
        try {
            double val = Double.parseDouble(texto.replace(",", ".").trim());
            return val > 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public static boolean esAnioValido(String texto) {
        if (texto == null || texto.isBlank()) return false;
        try {
            int anio = Integer.parseInt(texto.trim());
            return anio >= 1990 && anio <= 2030;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public static boolean esContrasenaSegura(String contrasena) {
        return contrasena != null && contrasena.length() >= 8;
    }
}
