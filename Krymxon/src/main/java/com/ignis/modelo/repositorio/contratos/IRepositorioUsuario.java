package com.ignis.modelo.repositorio.contratos;

import com.ignis.modelo.entidades.Usuario;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface IRepositorioUsuario {

    List<Usuario> findAll() throws SQLException;

    List<Usuario> buscar(String termino) throws SQLException;

    Optional<Usuario> findById(int id) throws SQLException;

    Optional<Usuario> findByUsername(String username) throws SQLException;

    Optional<Usuario> findByEmail(String email) throws SQLException;

    void insertar(Usuario usuario) throws SQLException;

    void actualizar(Usuario usuario) throws SQLException;

    void eliminar(int id) throws SQLException;

    void setActivo(int id, boolean activo) throws SQLException;

    void setRol(int id, String rol) throws SQLException;

    void desbloquear(int id) throws SQLException;

    void registrarIntentoFallido(String username) throws SQLException;

    void registrarLoginExitoso(String username) throws SQLException;

    void actualizarHash(String username, String nuevoHash) throws SQLException;

    int countActivos() throws SQLException;

    int countPendientes() throws SQLException;
}
