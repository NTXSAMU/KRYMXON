package com.ignis.modelo.enumeraciones;

public enum TipoCombustible {
    GASOLINA("Gasolina"),
    DIESEL("Diesel"),
    HIBRIDO("Hibrido"),
    ELECTRICO("Electrico");

    private final String etiqueta;
    TipoCombustible(String e) { this.etiqueta = e; }
    public String getEtiqueta() { return etiqueta; }

    public static TipoCombustible fromString(String v) {
        if (v == null) return GASOLINA;
        return switch (v.trim()) {
            case "Diesel"    -> DIESEL;
            case "Hibrido"   -> HIBRIDO;
            case "Electrico" -> ELECTRICO;
            default          -> GASOLINA;
        };
    }

    @Override public String toString() { return etiqueta; }
}
