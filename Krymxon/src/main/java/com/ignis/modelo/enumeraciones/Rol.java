package com.ignis.modelo.enumeraciones;

// Roles del sistema. Coincide con el ENUM 'rol' en MySQL.
public enum Rol {

    CLIENTE("Cliente"),
    EMPLEADO("Empleado"),
    ADMIN("Administrador");

    private final String etiqueta;

    Rol(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    // Convierte el String de MySQL al enum. Devuelve CLIENTE si el valor es nulo o desconocido.
    public static Rol fromString(String valor) {
        if (valor == null) return CLIENTE;
        return switch (valor.trim()) {
            case "Administrador", "ADMIN" -> ADMIN;
            case "Empleado",      "EMPLEADO" -> EMPLEADO;
            default -> CLIENTE;
        };
    }

    public String getEtiqueta() { return etiqueta; }

    @Override
    public String toString() { return etiqueta; }
}
