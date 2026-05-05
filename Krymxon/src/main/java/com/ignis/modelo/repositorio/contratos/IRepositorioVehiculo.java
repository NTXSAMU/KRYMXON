package com.ignis.modelo.repositorio.contratos;

import com.ignis.modelo.entidades.Vehiculo;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface IRepositorioVehiculo {

    List<Vehiculo> findAll() throws SQLException;

    List<Vehiculo> findDisponibles() throws SQLException;

    List<Vehiculo> buscar(String termino) throws SQLException;

    Optional<Vehiculo> findById(int id) throws SQLException;

    void insertar(Vehiculo vehiculo) throws SQLException;

    void actualizar(Vehiculo vehiculo) throws SQLException;

    void eliminar(int id) throws SQLException;

    void setDestacado(int id, boolean destacado) throws SQLException;

    void setDisponibilidad(int id, String disponibilidad) throws SQLException;

    int countDisponibles() throws SQLException;

    BigDecimal totalInventario() throws SQLException;
}
