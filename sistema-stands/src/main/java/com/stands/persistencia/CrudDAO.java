package com.stands.persistencia;

import com.stands.excepciones.StandsException;

import java.util.List;
import java.util.Optional;

public interface CrudDAO<T> {

    void insertar(T entidad) throws StandsException;

    void actualizar(T entidad) throws StandsException;

    void eliminar(int id) throws StandsException;

    Optional<T> buscar(int id) throws StandsException;

    List<T> listar() throws StandsException;
}
