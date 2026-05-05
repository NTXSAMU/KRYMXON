package com.ignis.modelo.repositorio.contratos;

import com.ignis.modelo.entidades.Consulta;

import java.sql.SQLException;
import java.util.List;

public interface IRepositorioConsulta {

    List<Consulta> findAll() throws SQLException;

    void insertar(Consulta consulta) throws SQLException;

    void marcarRespondida(int id) throws SQLException;

    void eliminar(int id) throws SQLException;

    int countPendientes() throws SQLException;
}
