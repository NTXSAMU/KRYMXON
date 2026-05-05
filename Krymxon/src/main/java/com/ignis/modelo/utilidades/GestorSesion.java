package com.ignis.modelo.utilidades;

import com.ignis.modelo.entidades.Usuario;
import com.ignis.modelo.enumeraciones.Rol;

/**
 * Singleton que mantiene el estado de la sesion activa del usuario.
 * Solo puede haber una sesion abierta a la vez (aplicacion de escritorio).
 */
public final class GestorSesion {

    private static Usuario usuarioActual = null;

    private GestorSesion() {}

    /** Inicia sesion almacenando el usuario autenticado. */
    public static void iniciarSesion(Usuario usuario) {
        usuarioActual = usuario;
    }

    /** Cierra la sesion activa. */
    public static void cerrarSesion() {
        usuarioActual = null;
    }

    /** Devuelve true si hay una sesion activa. */
    public static boolean haySesionActiva() {
        return usuarioActual != null;
    }

    /** Devuelve el usuario actualmente autenticado, o null si no hay sesion. */
    public static Usuario getUsuario() {
        return usuarioActual;
    }

    /** Devuelve el rol del usuario en sesion, o CLIENTE por defecto. */
    public static Rol getRol() {
        return usuarioActual != null ? usuarioActual.getRol() : Rol.CLIENTE;
    }

    /** Devuelve el nombre completo del usuario en sesion, o cadena vacia. */
    public static String getNombreUsuario() {
        return usuarioActual != null ? usuarioActual.getNombreCompleto() : "";
    }
}
