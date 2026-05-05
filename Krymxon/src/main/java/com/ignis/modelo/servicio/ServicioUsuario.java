package com.ignis.modelo.servicio;

import com.ignis.modelo.entidades.Usuario;
import com.ignis.modelo.enumeraciones.Rol;
import com.ignis.modelo.repositorio.contratos.IRepositorioUsuario;
import com.ignis.modelo.repositorio.implementacion.RepositorioUsuario;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;
import java.util.List;
import java.util.stream.Collectors;

public class ServicioUsuario {

    private static final Logger log = LoggerFactory.getLogger(ServicioUsuario.class);
    private final IRepositorioUsuario repo = new RepositorioUsuario(Rol.ADMIN);

    /** Todos los usuarios (cualquier rol) */
    public List<Usuario> obtenerTodos() throws SQLException { return repo.findAll(); }

    /** Solo clientes activos */
    public List<Usuario> obtenerClientes() throws SQLException {
        return repo.findAll().stream()
            .filter(u -> Rol.CLIENTE.equals(u.getRol()))
            .collect(Collectors.toList());
    }

    /** Solo staff: ADMIN y EMPLEADO */
    public List<Usuario> obtenerStaff() throws SQLException {
        return repo.findAll().stream()
            .filter(u -> !Rol.CLIENTE.equals(u.getRol()))
            .collect(Collectors.toList());
    }

    /** Busca en todos los usuarios */
    public List<Usuario> buscar(String termino) throws SQLException {
        if (termino == null || termino.isBlank()) return obtenerTodos();
        return repo.buscar(termino.trim());
    }

    /** Busca solo entre clientes */
    public List<Usuario> buscarClientes(String termino) throws SQLException {
        return buscar(termino).stream()
            .filter(u -> Rol.CLIENTE.equals(u.getRol()))
            .collect(Collectors.toList());
    }

    /** Busca solo entre staff */
    public List<Usuario> buscarStaff(String termino) throws SQLException {
        return buscar(termino).stream()
            .filter(u -> !Rol.CLIENTE.equals(u.getRol()))
            .collect(Collectors.toList());
    }

    public void insertar(Usuario u) throws SQLException {
        repo.insertar(u);
        log.info("Usuario creado: {} ({})", u.getUsername(), u.getRol());
    }

    public void setActivo(int id, boolean activo) throws SQLException {
        repo.setActivo(id, activo);
        log.info("Usuario {} activo={}", id, activo);
    }

    public void setRol(int id, String rol) throws SQLException {
        repo.setRol(id, rol);
        log.info("Rol de usuario {} cambiado a {}", id, rol);
    }

    public void desbloquear(int id) throws SQLException {
        repo.desbloquear(id);
        log.info("Cuenta de usuario {} desbloqueada", id);
    }

    public void eliminar(int id) throws SQLException {
        repo.eliminar(id);
        log.info("Usuario {} eliminado", id);
    }

    public int countActivos()    throws SQLException { return repo.countActivos(); }
    public int countPendientes() throws SQLException { return repo.countPendientes(); }
}
