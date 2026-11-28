package com.stands.controlador;

import com.stands.excepciones.DatosInvalidosException;
import com.stands.excepciones.EntidadNoEncontradaException;
import com.stands.excepciones.StandsException;
import com.stands.modelo.Stand;
import com.stands.persistencia.StandDAO;

import java.util.List;

public class StandController {

    private final StandDAO dao;

    public StandController(StandDAO dao) {
        this.dao = dao;
    }

    public void crear(Stand stand) throws StandsException {
        validar(stand);
        dao.insertar(stand);
    }

    public void modificar(Stand stand) throws StandsException {
        validar(stand);
        dao.actualizar(stand);
    }

    public void eliminar(int id) throws StandsException {
        dao.eliminar(id);
    }

    public Stand buscar(int id) throws StandsException {
        return dao.buscar(id).orElseThrow(() -> new EntidadNoEncontradaException("Stand", id));
    }

    public List<Stand> listar() throws StandsException {
        return dao.listar();
    }

    private void validar(Stand s) throws DatosInvalidosException {
        if (s.id() <= 0) {
            throw new DatosInvalidosException("el id debe ser positivo");
        }
        if (s.nombre() == null || s.nombre().isBlank()) {
            throw new DatosInvalidosException("el nombre del stand es obligatorio");
        }
        if (s.area() <= 0) {
            throw new DatosInvalidosException("el area debe ser mayor a cero");
        }
    }
}
