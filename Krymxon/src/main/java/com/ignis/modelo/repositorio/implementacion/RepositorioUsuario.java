package com.ignis.modelo.repositorio.implementacion;

import com.ignis.modelo.datos.GestorConexiones;
import com.ignis.modelo.entidades.Usuario;
import com.ignis.modelo.enumeraciones.Rol;
import com.ignis.modelo.repositorio.contratos.IRepositorioUsuario;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class RepositorioUsuario implements IRepositorioUsuario {

    private final Rol rolConexion;

    public RepositorioUsuario(Rol rolConexion) {
        this.rolConexion = rolConexion;
    }

    @Override
    public List<Usuario> findAll() throws SQLException {
        String sql = "SELECT * FROM Usuarios ORDER BY activo DESC, fecha_registro DESC";
        List<Usuario> lista = new ArrayList<>();
        Connection con = GestorConexiones.getConexion(rolConexion);
        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapear(rs));
        } finally {
            GestorConexiones.liberarConexion(rolConexion, con);
        }
        return lista;
    }

    @Override
    public List<Usuario> buscar(String termino) throws SQLException {
        String sql = "SELECT * FROM Usuarios WHERE nombre LIKE ? OR apellidos LIKE ? OR email LIKE ? ORDER BY fecha_registro DESC";
        String t = "%" + termino + "%";
        List<Usuario> lista = new ArrayList<>();
        Connection con = GestorConexiones.getConexion(rolConexion);
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, t); ps.setString(2, t); ps.setString(3, t);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapear(rs));
            }
        } finally {
            GestorConexiones.liberarConexion(rolConexion, con);
        }
        return lista;
    }

    @Override
    public Optional<Usuario> findById(int id) throws SQLException {
        String sql = "SELECT * FROM Usuarios WHERE id_usuario = ?";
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
    public Optional<Usuario> findByUsername(String username) throws SQLException {
        String sql = "SELECT * FROM Usuarios WHERE username = ?";
        Connection con = GestorConexiones.getConexion(rolConexion);
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username.trim().toLowerCase());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } finally {
            GestorConexiones.liberarConexion(rolConexion, con);
        }
    }

    @Override
    public Optional<Usuario> findByEmail(String email) throws SQLException {
        String sql = "SELECT * FROM Usuarios WHERE email = ?";
        Connection con = GestorConexiones.getConexion(rolConexion);
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, email.trim().toLowerCase());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } finally {
            GestorConexiones.liberarConexion(rolConexion, con);
        }
    }

    @Override
    public void insertar(Usuario u) throws SQLException {
        String sql = "INSERT INTO Usuarios (nombre, apellidos, email, telefono, dni, username, " +
                     "password_hash, rol, activo) VALUES (?,?,?,?,?,?,?,?,?)";
        Connection con = GestorConexiones.getConexion(rolConexion);
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, u.getNombre());
            ps.setString(2, u.getApellidos());
            ps.setString(3, u.getEmail());
            ps.setString(4, u.getTelefono());
            ps.setString(5, u.getDni());
            ps.setString(6, u.getUsername());
            ps.setString(7, u.getPasswordHash());
            ps.setString(8, u.getRol().getEtiqueta());
            ps.setBoolean(9, u.isActivo());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) u.setId(keys.getInt(1));
            }
        } finally {
            GestorConexiones.liberarConexion(rolConexion, con);
        }
    }

    @Override
    public void actualizar(Usuario u) throws SQLException {
        String sql = "UPDATE Usuarios SET nombre=?, apellidos=?, email=?, telefono=?, dni=?, " +
                     "rol=?, activo=? WHERE id_usuario=?";
        Connection con = GestorConexiones.getConexion(rolConexion);
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, u.getNombre());
            ps.setString(2, u.getApellidos());
            ps.setString(3, u.getEmail());
            ps.setString(4, u.getTelefono());
            ps.setString(5, u.getDni());
            ps.setString(6, u.getRol().getEtiqueta());
            ps.setBoolean(7, u.isActivo());
            ps.setInt(8, u.getId());
            ps.executeUpdate();
        } finally {
            GestorConexiones.liberarConexion(rolConexion, con);
        }
    }

    @Override
    public void eliminar(int id) throws SQLException {
        ejecutar("DELETE FROM Usuarios WHERE id_usuario=?", id);
    }

    @Override
    public void setActivo(int id, boolean activo) throws SQLException {
        String sql = "UPDATE Usuarios SET activo=? WHERE id_usuario=?";
        Connection con = GestorConexiones.getConexion(rolConexion);
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setBoolean(1, activo); ps.setInt(2, id);
            ps.executeUpdate();
        } finally {
            GestorConexiones.liberarConexion(rolConexion, con);
        }
    }

    @Override
    public void setRol(int id, String rol) throws SQLException {
        String sql = "UPDATE Usuarios SET rol=? WHERE id_usuario=?";
        Connection con = GestorConexiones.getConexion(rolConexion);
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, rol); ps.setInt(2, id);
            ps.executeUpdate();
        } finally {
            GestorConexiones.liberarConexion(rolConexion, con);
        }
    }

    @Override
    public void desbloquear(int id) throws SQLException {
        String sql = "UPDATE Usuarios SET bloqueado=FALSE, intentos_fallidos=0 WHERE id_usuario=?";
        Connection con = GestorConexiones.getConexion(rolConexion);
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } finally {
            GestorConexiones.liberarConexion(rolConexion, con);
        }
    }

    private static final int MAX_INTENTOS = 3;

    @Override
    public void registrarIntentoFallido(String username) throws SQLException {
        Connection con = GestorConexiones.getConexion(rolConexion);
        try (PreparedStatement ps1 = con.prepareStatement(
                "UPDATE Usuarios SET intentos_fallidos = intentos_fallidos + 1 WHERE username=?");
             PreparedStatement ps2 = con.prepareStatement(
                "UPDATE Usuarios SET bloqueado=TRUE WHERE username=? AND intentos_fallidos >= " + MAX_INTENTOS)) {
            ps1.setString(1, username); ps1.executeUpdate();
            ps2.setString(1, username); ps2.executeUpdate();
        } finally {
            GestorConexiones.liberarConexion(rolConexion, con);
        }
    }

    @Override
    public void registrarLoginExitoso(String username) throws SQLException {
        String sql = "UPDATE Usuarios SET intentos_fallidos=0, ultimo_acceso=NOW() WHERE username=?";
        Connection con = GestorConexiones.getConexion(rolConexion);
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username); ps.executeUpdate();
        } finally {
            GestorConexiones.liberarConexion(rolConexion, con);
        }
    }

    @Override
    public void actualizarHash(String username, String nuevoHash) throws SQLException {
        String sql = "UPDATE Usuarios SET password_hash=? WHERE username=?";
        Connection con = GestorConexiones.getConexion(rolConexion);
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nuevoHash);
            ps.setString(2, username);
            ps.executeUpdate();
        } finally {
            GestorConexiones.liberarConexion(rolConexion, con);
        }
    }

    @Override
    public int countActivos() throws SQLException {
        return count("SELECT COUNT(*) FROM Usuarios WHERE activo=1");
    }

    @Override
    public int countPendientes() throws SQLException {
        return count("SELECT COUNT(*) FROM Usuarios WHERE activo=0");
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private void ejecutar(String sql, int id) throws SQLException {
        Connection con = GestorConexiones.getConexion(rolConexion);
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id); ps.executeUpdate();
        } finally {
            GestorConexiones.liberarConexion(rolConexion, con);
        }
    }

    private int count(String sql) throws SQLException {
        Connection con = GestorConexiones.getConexion(rolConexion);
        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            return rs.next() ? rs.getInt(1) : 0;
        } finally {
            GestorConexiones.liberarConexion(rolConexion, con);
        }
    }

    private Usuario mapear(ResultSet rs) throws SQLException {
        Usuario u = new Usuario();
        u.setId(rs.getInt("id_usuario"));
        u.setNombre(rs.getString("nombre"));
        u.setApellidos(rs.getString("apellidos"));
        u.setEmail(rs.getString("email"));
        u.setTelefono(rs.getString("telefono"));
        u.setDni(rs.getString("dni"));
        u.setUsername(rs.getString("username"));
        u.setPasswordHash(rs.getString("password_hash"));
        u.setRol(Rol.fromString(rs.getString("rol")));
        u.setActivo(rs.getBoolean("activo"));
        u.setIntentosFallidos(rs.getInt("intentos_fallidos"));
        u.setBloqueado(rs.getBoolean("bloqueado"));
        Timestamp ts = rs.getTimestamp("fecha_registro");
        if (ts != null) u.setFechaRegistro(ts.toLocalDateTime());
        Timestamp ua = rs.getTimestamp("ultimo_acceso");
        if (ua != null) u.setUltimoAcceso(ua.toLocalDateTime());
        return u;
    }
}
