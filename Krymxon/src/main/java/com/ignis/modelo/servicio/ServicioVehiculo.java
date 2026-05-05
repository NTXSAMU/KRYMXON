package com.ignis.modelo.servicio;

import com.ignis.modelo.entidades.Vehiculo;
import com.ignis.modelo.enumeraciones.Disponibilidad;
import com.ignis.modelo.enumeraciones.Rol;
import com.ignis.modelo.repositorio.contratos.IRepositorioVehiculo;
import com.ignis.modelo.repositorio.implementacion.RepositorioVehiculo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class ServicioVehiculo {

    private static final Logger log = LoggerFactory.getLogger(ServicioVehiculo.class);
    // Usar ADMIN para garantizar acceso completo al catalogo desde el panel de gestion
    private final IRepositorioVehiculo repo = new RepositorioVehiculo(Rol.ADMIN);

    public List<Vehiculo> obtenerTodos() throws SQLException {
        return repo.findAll();
    }

    public List<Vehiculo> obtenerDisponibles() throws SQLException {
        return repo.findDisponibles();
    }

    public List<Vehiculo> buscar(String termino) throws SQLException {
        if (termino == null || termino.isBlank()) return obtenerTodos();
        return repo.buscar(termino.trim());
    }

    public Optional<Vehiculo> findById(int id) throws SQLException {
        return repo.findById(id);
    }

    public void guardar(Vehiculo vehiculo) throws SQLException {
        validar(vehiculo);
        if (vehiculo.getId() == 0) {
            repo.insertar(vehiculo);
            log.info("Vehiculo insertado: {}", vehiculo.getResumen());
        } else {
            repo.actualizar(vehiculo);
            log.info("Vehiculo actualizado: {}", vehiculo.getResumen());
        }
    }

    public void eliminar(int id) throws SQLException {
        repo.eliminar(id);
        log.info("Vehiculo eliminado id={}", id);
    }

    public void toggleDestacado(Vehiculo vehiculo) throws SQLException {
        repo.setDestacado(vehiculo.getId(), !vehiculo.isDestacado());
        log.info("Destacado toggled para vehiculo id={}", vehiculo.getId());
    }

    public void marcarVendido(int idVehiculo) throws SQLException {
        repo.setDisponibilidad(idVehiculo, Disponibilidad.VENDIDO.getEtiqueta());
        log.info("Vehiculo {} marcado como vendido", idVehiculo);
    }

    public int countDisponibles() throws SQLException {
        return repo.countDisponibles();
    }

    public BigDecimal totalInventario() throws SQLException {
        return repo.totalInventario();
    }

    private void validar(Vehiculo v) {
        if (v.getMarca() == null || v.getMarca().isBlank())
            throw new IllegalArgumentException("La marca es obligatoria.");
        if (v.getModelo() == null || v.getModelo().isBlank())
            throw new IllegalArgumentException("El modelo es obligatorio.");
        if (v.getAnio() < 1990 || v.getAnio() > 2030)
            throw new IllegalArgumentException("El ano debe estar entre 1990 y 2030.");
        if (v.getPrecio() == null || v.getPrecio().compareTo(BigDecimal.ZERO) <= 0)
            throw new IllegalArgumentException("El precio debe ser mayor que 0.");
    }
}
