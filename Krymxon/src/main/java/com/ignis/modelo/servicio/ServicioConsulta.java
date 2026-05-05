package com.ignis.modelo.servicio;

import com.ignis.modelo.entidades.Consulta;
import com.ignis.modelo.enumeraciones.Rol;
import com.ignis.modelo.repositorio.contratos.IRepositorioConsulta;
import com.ignis.modelo.repositorio.implementacion.RepositorioConsulta;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;
import java.util.List;

public class ServicioConsulta {

    private static final Logger log = LoggerFactory.getLogger(ServicioConsulta.class);
    private final IRepositorioConsulta repo = new RepositorioConsulta(Rol.ADMIN);

    public List<Consulta> obtenerTodas() throws SQLException { return repo.findAll(); }

    public void insertar(Consulta consulta) throws SQLException {
        if (consulta.getNombre() == null || consulta.getNombre().isBlank())
            throw new IllegalArgumentException("El nombre es obligatorio.");
        if (consulta.getEmail() == null || consulta.getEmail().isBlank())
            throw new IllegalArgumentException("El email es obligatorio.");
        if (consulta.getMensaje() == null || consulta.getMensaje().isBlank())
            throw new IllegalArgumentException("El mensaje es obligatorio.");
        repo.insertar(consulta);
        log.info("Consulta registrada de: {}", consulta.getEmail());
    }

    public void marcarRespondida(int id) throws SQLException {
        repo.marcarRespondida(id);
        log.info("Consulta {} marcada como respondida", id);
    }

    public void eliminar(int id) throws SQLException {
        repo.eliminar(id);
        log.info("Consulta {} eliminada", id);
    }

    public int countPendientes() throws SQLException { return repo.countPendientes(); }
}
