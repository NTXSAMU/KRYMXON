package com.ignis.modelo.repositorio.contratos;

import com.ignis.modelo.entidades.Venta;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface IRepositorioVenta {

    List<Venta> findAll() throws SQLException;

    Optional<Venta> findById(int id) throws SQLException;

    void insertar(Venta venta) throws SQLException;

    void actualizar(Venta venta) throws SQLException;

    void eliminar(int id) throws SQLException;

    int countTotal() throws SQLException;
}
