package com.ignis.modelo.enumeraciones;

public enum FormaPago {
    CONTADO("Contado"),
    FINANCIACION("Financiacion"),
    TRANSFERENCIA("Transferencia");

    private final String etiqueta;
    FormaPago(String e) { this.etiqueta = e; }
    public String getEtiqueta() { return etiqueta; }

    public static FormaPago fromString(String v) {
        if (v == null) return CONTADO;
        return switch (v.trim()) {
            case "Financiacion"   -> FINANCIACION;
            case "Transferencia"  -> TRANSFERENCIA;
            default               -> CONTADO;
        };
    }

    @Override public String toString() { return etiqueta; }
}
