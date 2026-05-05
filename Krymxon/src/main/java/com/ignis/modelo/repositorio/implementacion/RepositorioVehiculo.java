package com.ignis.modelo.repositorio.implementacion;

import com.ignis.modelo.datos.GestorConexiones;
import com.ignis.modelo.entidades.Vehiculo;
import com.ignis.modelo.enumeraciones.Disponibilidad;
import com.ignis.modelo.enumeraciones.Rol;
import com.ignis.modelo.enumeraciones.TipoCombustible;
import com.ignis.modelo.repositorio.contratos.IRepositorioVehiculo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class RepositorioVehiculo implements IRepositorioVehiculo {

    private static final Logger log = LoggerFactory.getLogger(RepositorioVehiculo.class);
    private final Rol rolConexion;

    public RepositorioVehiculo(Rol rolConexion) {
        this.rolConexion = rolConexion;
    }

    @Override
    public List<Vehiculo> findAll() throws SQLException {
        return query("SELECT * FROM Vehiculos ORDER BY fecha_entrada DESC", null);
    }

    @Override
    public List<Vehiculo> findDisponibles() throws SQLException {
        return query("SELECT * FROM Vehiculos WHERE disponibilidad='Disponible' ORDER BY destacado DESC, fecha_entrada DESC", null);
    }

    @Override
    public List<Vehiculo> buscar(String termino) throws SQLException {
        String sql = "SELECT * FROM Vehiculos WHERE marca LIKE ? OR modelo LIKE ? OR matricula LIKE ? ORDER BY fecha_entrada DESC";
        String t = "%" + termino + "%";
        return query(sql, new Object[]{t, t, t});
    }

    @Override
    public Optional<Vehiculo> findById(int id) throws SQLException {
        List<Vehiculo> res = query("SELECT * FROM Vehiculos WHERE id_vehiculo=?", new Object[]{id});
        return res.isEmpty() ? Optional.empty() : Optional.of(res.get(0));
    }

    @Override
    public void insertar(Vehiculo v) throws SQLException {
        String sql = "INSERT INTO Vehiculos (matricula, marca, modelo, anio, color, kilometros, num_puertas, " +
                     "tipo_combustible, traccion, potencia_cv, aceleracion_0_100, precio, estado, " +
                     "disponibilidad, descripcion, imagen_url, destacado) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
        Connection con = GestorConexiones.getConexion(rolConexion);
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            setParams(ps, v);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) v.setId(keys.getInt(1));
            }
        } finally {
            GestorConexiones.liberarConexion(rolConexion, con);
        }
    }

    @Override
    public void actualizar(Vehiculo v) throws SQLException {
        String sql = "UPDATE Vehiculos SET matricula=?, marca=?, modelo=?, anio=?, color=?, kilometros=?, " +
                     "num_puertas=?, tipo_combustible=?, traccion=?, potencia_cv=?, aceleracion_0_100=?, " +
                     "precio=?, estado=?, disponibilidad=?, descripcion=?, imagen_url=?, destacado=? " +
                     "WHERE id_vehiculo=?";
        Connection con = GestorConexiones.getConexion(rolConexion);
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            setParams(ps, v);
            ps.setInt(18, v.getId());
            ps.executeUpdate();
        } finally {
            GestorConexiones.liberarConexion(rolConexion, con);
        }
    }

    @Override
    public void eliminar(int id) throws SQLException {
        exec("DELETE FROM Vehiculos WHERE id_vehiculo=?", new Object[]{id});
    }

    @Override
    public void setDestacado(int id, boolean destacado) throws SQLException {
        exec("UPDATE Vehiculos SET destacado=? WHERE id_vehiculo=?", new Object[]{destacado, id});
    }

    @Override
    public void setDisponibilidad(int id, String disponibilidad) throws SQLException {
        exec("UPDATE Vehiculos SET disponibilidad=? WHERE id_vehiculo=?", new Object[]{disponibilidad, id});
    }

    @Override
    public int countDisponibles() throws SQLException {
        return count("SELECT COUNT(*) FROM Vehiculos WHERE disponibilidad='Disponible'");
    }

    @Override
    public BigDecimal totalInventario() throws SQLException {
        Connection con = GestorConexiones.getConexion(rolConexion);
        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT COALESCE(SUM(precio),0) FROM Vehiculos WHERE disponibilidad='Disponible'")) {
            return rs.next() ? rs.getBigDecimal(1) : BigDecimal.ZERO;
        } finally {
            GestorConexiones.liberarConexion(rolConexion, con);
        }
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private List<Vehiculo> query(String sql, Object[] params) throws SQLException {
        List<Vehiculo> lista = new ArrayList<>();
        Connection con = GestorConexiones.getConexion(rolConexion);
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            if (params != null)
                for (int i = 0; i < params.length; i++) ps.setObject(i + 1, params[i]);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapear(rs));
            }
        } finally {
            GestorConexiones.liberarConexion(rolConexion, con);
        }
        return lista;
    }

    private void exec(String sql, Object[] params) throws SQLException {
        Connection con = GestorConexiones.getConexion(rolConexion);
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            if (params != null)
                for (int i = 0; i < params.length; i++) ps.setObject(i + 1, params[i]);
            ps.executeUpdate();
        } finally {
            GestorConexiones.liberarConexion(rolConexion, con);
        }
    }

    private int count(String sql) throws SQLException {
        Connection con = GestorConexiones.getConexion(rolConexion);
        try (Statement st = con.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            return rs.next() ? rs.getInt(1) : 0;
        } finally {
            GestorConexiones.liberarConexion(rolConexion, con);
        }
    }

    private void setParams(PreparedStatement ps, Vehiculo v) throws SQLException {
        ps.setString(1, v.getMatricula());
        ps.setString(2, v.getMarca());
        ps.setString(3, v.getModelo());
        ps.setInt(4, v.getAnio());
        ps.setString(5, v.getColor());
        ps.setInt(6, v.getKilometros());
        ps.setInt(7, v.getNumPuertas());
        ps.setString(8, v.getTipoCombustible() != null ? v.getTipoCombustible().getEtiqueta() : "Gasolina");
        ps.setString(9, v.getTraccion());
        ps.setInt(10, v.getPotenciaCv());
        ps.setDouble(11, v.getAceleracion());
        ps.setBigDecimal(12, v.getPrecio());
        ps.setString(13, v.getEstado());
        ps.setString(14, v.getDisponibilidad() != null ? v.getDisponibilidad().getEtiqueta() : "Disponible");
        ps.setString(15, v.getDescripcion());
        ps.setString(16, v.getImagenUrl());
        ps.setBoolean(17, v.isDestacado());
    }

    private Vehiculo mapear(ResultSet rs) throws SQLException {
        Vehiculo v = new Vehiculo();
        v.setId(rs.getInt("id_vehiculo"));
        v.setMatricula(rs.getString("matricula"));
        v.setMarca(rs.getString("marca"));
        v.setModelo(rs.getString("modelo"));
        v.setAnio(rs.getInt("anio"));
        v.setColor(rs.getString("color"));
        v.setKilometros(rs.getInt("kilometros"));
        v.setNumPuertas(rs.getInt("num_puertas"));
        v.setTipoCombustible(TipoCombustible.fromString(rs.getString("tipo_combustible")));
        v.setTraccion(rs.getString("traccion"));
        v.setPotenciaCv(rs.getInt("potencia_cv"));
        v.setAceleracion(rs.getDouble("aceleracion_0_100"));
        v.setPrecio(rs.getBigDecimal("precio"));
        v.setEstado(rs.getString("estado"));
        v.setDisponibilidad(Disponibilidad.fromString(rs.getString("disponibilidad")));
        v.setDescripcion(rs.getString("descripcion"));
        v.setImagenUrl(rs.getString("imagen_url"));
        v.setDestacado(rs.getBoolean("destacado"));
        Timestamp ts = rs.getTimestamp("fecha_entrada");
        if (ts != null) v.setFechaEntrada(ts.toLocalDateTime());
        return v;
    }
}
