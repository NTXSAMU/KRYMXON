package com.ignis.modelo.entidades;

import com.ignis.modelo.enumeraciones.Rol;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.Objects;

@Getter
@Setter
public class Usuario {

    private int id;
    private String nombre;
    private String apellidos;
    private String email;
    private String telefono;
    private String dni;
    private String username;
    private String passwordHash;
    private Rol rol;
    private boolean activo;
    private int intentosFallidos;
    private boolean bloqueado;
    private LocalDateTime fechaRegistro;
    private LocalDateTime ultimoAcceso;

    public Usuario() {}

    public Usuario(String nombre, String apellidos, String email, String username,
                   String passwordHash, Rol rol) {
        this.nombre = nombre;
        this.apellidos = apellidos;
        this.email = email;
        this.username = username;
        this.passwordHash = passwordHash;
        this.rol = rol;
        this.activo = true;
    }

    // Nombre completo para mostrar en la interfaz
    public String getNombreCompleto() {
        StringBuilder sb = new StringBuilder(nombre != null ? nombre : "");
        if (apellidos != null && !apellidos.isBlank()) sb.append(" ").append(apellidos);
        return sb.toString().trim();
    }

    // Iniciales para avatares (ej. "CM" para Carlos Martinez)
    public String getIniciales() {
        String i1 = nombre != null && !nombre.isEmpty() ? String.valueOf(nombre.charAt(0)) : "";
        String i2 = apellidos != null && !apellidos.isEmpty() ? String.valueOf(apellidos.charAt(0)) : "";
        return (i1 + i2).toUpperCase();
    }

    // Cuenta operativa: activa y no bloqueada
    public boolean estaOperativo() {
        return activo && !bloqueado;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Usuario u)) return false;
        return id == u.id;
    }

    @Override
    public int hashCode() { return Objects.hash(id); }

    @Override
    public String toString() {
        return id + " - " + getNombreCompleto() + " <" + email + "> [" + rol + "]";
    }
}
