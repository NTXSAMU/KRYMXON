package com.ignis.modelo.enumeraciones;

public enum Disponibilidad {
    DISPONIBLE("Disponible"),
    RESERVADO("Reservado"),
    VENDIDO("Vendido");

    private final String etiqueta;
    Disponibilidad(String e) { this.etiqueta = e; }
    public String getEtiqueta() { return etiqueta; }

    public static Disponibilidad fromString(String v) {
        if (v == null) return DISPONIBLE;
        return switch (v.trim()) {
            case "Reservado" -> RESERVADO;
            case "Vendido"   -> VENDIDO;
            default          -> DISPONIBLE;
        };
    }

    @Override public String toString() { return etiqueta; }
}
