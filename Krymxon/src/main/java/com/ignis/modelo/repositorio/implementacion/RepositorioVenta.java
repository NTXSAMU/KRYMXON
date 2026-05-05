package com.ignis.modelo.repositorio.implementacion;

import com.ignis.modelo.datos.GestorConexiones;
import com.ignis.modelo.entidades.Venta;
import com.ignis.modelo.enumeraciones.FormaPago;
import com.ignis.modelo.enumeraciones.Rol;
import com.ignis.modelo.repositorio.contratos.IRepositorioVenta;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class RepositorioVenta implements IRepositorioVenta {

    private final Rol rolConexion;

    public RepositorioVenta(Rol rolConexion) {
        this.rolConexion = rolConexion;
    }

    @Override
    public List<Venta> findAll() throws SQLException {
        String sql =
            "SELECT v.id_venta, v.id_vehiculo, v.id_cliente, v.id_empleado, " +
            "  v.precio_final, v.forma_pago, v.fecha_venta, v.estado, " +
            "  CONCAT(vh.marca,' ',vh.modelo,' ',vh.anio) AS vehiculo_desc, " +
            "  CONCAT(c.nombre,' ',c.apellidos) AS cliente_nombre " +
            "FROM Ventas v " +
            "JOIN Vehiculos vh ON v.id_vehiculo = vh.id_vehiculo " +
            "JOIN Usuarios  c  ON v.id_cliente  = c.id_usuario " +
            "ORDER BY v.fecha_venta DESC";
        List<Venta> lista = new ArrayList<>();
        Connection con = GestorConexiones.getConexion(rolConexion);
        try (Statement st = con.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) lista.add(mapear(rs));
        } finally {
            GestorConexiones.liberarConexion(rolConexion, con);
        }
        return lista;
    }

    @Override
    public Optional<Venta> findById(int id) throws SQLException {
        String sql = "SELECT v.*, CONCAT(vh.marca,' ',vh.modelo,' ',vh.anio) AS vehiculo_desc, " +
                     "CONCAT(c.nombre,' ',c.apellidos) AS cliente_nombre " +
                     "FROM Ventas v JOIN Vehiculos vh ON v.id_vehiculo=vh.id_vehiculo " +
                     "JOIN Usuarios c ON v.id_cliente=c.id_usuario WHERE v.id_venta=?";
        Connection con = GestorConexiones.getConexion(rolConexion);
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } finally {
            GestorConexiones.liberarConexion(rolConexion, con);
        }
    }

    @Override
    public void insertar(Venta venta) throws SQLException {
        String sql = "INSERT INTO Ventas (id_vehiculo, id_cliente, id_empleado, precio_final, forma_pago, estado) " +
                     "VALUES (?,?,?,?,?,?)";
        Connection con = GestorConexiones.getConexion(rolConexion);
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, venta.getIdVehiculo());
            ps.setInt(2, venta.getIdCliente());
            if (venta.getIdEmpleado() > 0) ps.setInt(3, venta.getIdEmpleado());
            else ps.setNull(3, Types.INTEGER);
            ps.setBigDecimal(4, venta.getPrecioFinal());
            ps.setString(5, venta.getFormaPago() != null ? venta.getFormaPago().getEtiqueta() : "Contado");
            ps.setString(6, venta.getEstado());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) venta.setId(keys.getInt(1));
            }
        } finally {
            GestorConexiones.liberarConexion(rolConexion, con);
        }
    }

    @Override
    public void actualizar(Venta venta) throws SQLException {
        String sql = "UPDATE Ventas SET estado=? WHERE id_venta=?";
        Connection con = GestorConexiones.getConexion(rolConexion);
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, venta.getEstado()); ps.setInt(2, venta.getId());
            ps.executeUpdate();
        } finally {
            GestorConexiones.liberarConexion(rolConexion, con);
        }
    }

    @Override
    public void eliminar(int id) throws SQLException {
        Connection con = GestorConexiones.getConexion(rolConexion);
        try (PreparedStatement ps = con.prepareStatement("DELETE FROM Ventas WHERE id_venta=?")) {
            ps.setInt(1, id); ps.executeUpdate();
        } finally {
            GestorConexiones.liberarConexion(rolConexion, con);
        }
    }

    @Override
    public int countTotal() throws SQLException {
        Connection con = GestorConexiones.getConexion(rolConexion);
        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM Ventas")) {
            return rs.next() ? rs.getInt(1) : 0;
        } finally {
            GestorConexiones.liberarConexion(rolConexion, con);
        }
    }

    private Venta mapear(ResultSet rs) throws SQLException {
        Venta v = new Venta();
        v.setId(rs.getInt("id_venta"));
        v.setIdVehiculo(rs.getInt("id_vehiculo"));
        v.setIdCliente(rs.getInt("id_cliente"));
        v.setIdEmpleado(rs.getInt("id_empleado"));
        v.setPrecioFinal(rs.getBigDecimal("precio_final"));
        v.setFormaPago(FormaPago.fromString(rs.getString("forma_pago")));
        Timestamp ts = rs.getTimestamp("fecha_venta");
        if (ts != null) v.setFechaVenta(ts.toLocalDateTime());
        v.setEstado(rs.getString("estado"));
        // Info desnormalizada para display
        try {
            String vDesc = rs.getString("vehiculo_desc");
            String cNom  = rs.getString("cliente_nombre");
            if (vDesc != null) {
                com.ignis.modelo.entidades.Vehiculo vh = new com.ignis.modelo.entidades.Vehiculo();
                vh.setMarca(vDesc); vh.setModelo(""); vh.setAnio(0);
                v.setVehiculo(vh);
            }
            if (cNom != null) {
                com.ignis.modelo.entidades.Usuario u = new com.ignis.modelo.entidades.Usuario();
                u.setNombre(cNom); v.setCliente(u);
            }
        } catch (SQLException ignored) {}
        return v;
    }
}
