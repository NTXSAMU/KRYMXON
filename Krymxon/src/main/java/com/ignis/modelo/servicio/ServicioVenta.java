package com.ignis.modelo.servicio;

import com.ignis.modelo.entidades.Venta;
import com.ignis.modelo.enumeraciones.Rol;
import com.ignis.modelo.repositorio.contratos.IRepositorioVenta;
import com.ignis.modelo.repositorio.contratos.IRepositorioVehiculo;
import com.ignis.modelo.repositorio.implementacion.RepositorioVenta;
import com.ignis.modelo.repositorio.implementacion.RepositorioVehiculo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;
import java.util.List;

public class ServicioVenta {

    private static final Logger log = LoggerFactory.getLogger(ServicioVenta.class);
    private final IRepositorioVenta    repoVenta    = new RepositorioVenta(Rol.ADMIN);
    private final IRepositorioVehiculo repoVehiculo = new RepositorioVehiculo(Rol.ADMIN);

    public List<Venta> obtenerTodas() throws SQLException { return repoVenta.findAll(); }

    /**
     * Registra la venta y marca el vehiculo como VENDIDO en la misma operacion.
     */
    public void registrar(Venta venta) throws SQLException {
        if (venta.getPrecioFinal() == null || venta.getPrecioFinal().signum() <= 0)
            throw new IllegalArgumentException("El precio final debe ser mayor que 0.");

        // 1. Insertar la venta
        repoVenta.insertar(venta);

        // 2. Marcar el vehiculo como vendido automaticamente
        repoVehiculo.setDisponibilidad(venta.getIdVehiculo(), "Vendido");

        log.info("Venta registrada id={} - vehiculo {} marcado como Vendido",
                 venta.getId(), venta.getIdVehiculo());
    }

    public void actualizarEstado(Venta venta) throws SQLException {
        repoVenta.actualizar(venta);
        log.info("Estado de venta {} → {}", venta.getId(), venta.getEstado());
    }

    public void eliminar(int id) throws SQLException {
        repoVenta.eliminar(id);
        log.info("Venta {} eliminada", id);
    }

    public int countTotal() throws SQLException { return repoVenta.countTotal(); }
}
