package com.ignis.modelo.repositorio.implementacion;

import com.ignis.modelo.datos.GestorConexiones;
import com.ignis.modelo.entidades.Consulta;
import com.ignis.modelo.enumeraciones.Rol;
import com.ignis.modelo.repositorio.contratos.IRepositorioConsulta;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RepositorioConsulta implements IRepositorioConsulta {

    private final Rol rolConexion;

    public RepositorioConsulta(Rol rolConexion) {
        this.rolConexion = rolConexion;
    }

    @Override
    public List<Consulta> findAll() throws SQLException {
        String sql =
            "SELECT c.id_consulta, c.id_vehiculo, c.nombre, c.email, c.telefono, c.mensaje, " +
            "  c.fecha_consulta, c.respondida, " +
            "  COALESCE(CONCAT(v.marca,' ',v.modelo),'-') AS vehiculo_desc " +
            "FROM Consultas c " +
            "LEFT JOIN Vehiculos v ON c.id_vehiculo = v.id_vehiculo " +
            "ORDER BY c.respondida ASC, c.fecha_consulta DESC";
        List<Consulta> lista = new ArrayList<>();
        Connection con = GestorConexiones.getConexion(rolConexion);
        try (Statement st = con.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) lista.add(mapear(rs));
        } finally {
            GestorConexiones.liberarConexion(rolConexion, con);
        }
        return lista;
    }

    @Override
    public void insertar(Consulta consulta) throws SQLException {
        String sql = "INSERT INTO Consultas (id_vehiculo, nombre, email, telefono, mensaje) VALUES (?,?,?,?,?)";
        Connection con = GestorConexiones.getConexion(rolConexion);
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            if (consulta.getIdVehiculo() > 0) ps.setInt(1, consulta.getIdVehiculo());
            else ps.setNull(1, java.sql.Types.INTEGER);
            ps.setString(2, consulta.getNombre());
            ps.setString(3, consulta.getEmail());
            ps.setString(4, consulta.getTelefono());
            ps.setString(5, consulta.getMensaje());
            ps.executeUpdate();
        } finally {
            GestorConexiones.liberarConexion(rolConexion, con);
        }
    }

    @Override
    public void marcarRespondida(int id) throws SQLException {
        Connection con = GestorConexiones.getConexion(rolConexion);
        try (PreparedStatement ps = con.prepareStatement(
                "UPDATE Consultas SET respondida=1 WHERE id_consulta=?")) {
            ps.setInt(1, id); ps.executeUpdate();
        } finally {
            GestorConexiones.liberarConexion(rolConexion, con);
        }
    }

    @Override
    public void eliminar(int id) throws SQLException {
        Connection con = GestorConexiones.getConexion(rolConexion);
        try (PreparedStatement ps = con.prepareStatement(
                "DELETE FROM Consultas WHERE id_consulta=?")) {
            ps.setInt(1, id); ps.executeUpdate();
        } finally {
            GestorConexiones.liberarConexion(rolConexion, con);
        }
    }

    @Override
    public int countPendientes() throws SQLException {
        Connection con = GestorConexiones.getConexion(rolConexion);
        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM Consultas WHERE respondida=0")) {
            return rs.next() ? rs.getInt(1) : 0;
        } finally {
            GestorConexiones.liberarConexion(rolConexion, con);
        }
    }

    private Consulta mapear(ResultSet rs) throws SQLException {
        Consulta c = new Consulta();
        c.setId(rs.getInt("id_consulta"));
        int idV = rs.getInt("id_vehiculo");
        if (!rs.wasNull()) c.setIdVehiculo(idV);
        c.setNombre(rs.getString("nombre"));
        c.setEmail(rs.getString("email"));
        c.setTelefono(rs.getString("telefono"));
        c.setMensaje(rs.getString("mensaje"));
        Timestamp ts = rs.getTimestamp("fecha_consulta");
        if (ts != null) c.setFechaConsulta(ts.toLocalDateTime());
        c.setRespondida(rs.getBoolean("respondida"));
        // Vehiculo desnormalizado
        String vDesc = rs.getString("vehiculo_desc");
        if (vDesc != null && !vDesc.equals("-")) {
            com.ignis.modelo.entidades.Vehiculo v = new com.ignis.modelo.entidades.Vehiculo();
            v.setMarca(vDesc); v.setModelo(""); v.setAnio(0);
            c.setVehiculo(v);
        }
        return c;
    }
}
