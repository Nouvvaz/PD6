package com.stands.controlador;

import com.stands.excepciones.DatosInvalidosException;
import com.stands.excepciones.EntidadNoEncontradaException;
import com.stands.excepciones.StandsException;
import com.stands.modelo.Editorial;
import com.stands.persistencia.EditorialDAO;

import java.util.List;

public class EditorialController {

    private final EditorialDAO dao;

    public EditorialController(EditorialDAO dao) {
        this.dao = dao;
    }

    public void crear(Editorial editorial) throws StandsException {
        validar(editorial);
        dao.insertar(editorial);
    }

    public void modificar(Editorial editorial) throws StandsException {
        validar(editorial);
        dao.actualizar(editorial);
    }

    public void eliminar(int id) throws StandsException {
        dao.eliminar(id);
    }

    public Editorial buscar(int id) throws StandsException {
        return dao.buscar(id).orElseThrow(() -> new EntidadNoEncontradaException("Editorial", id));
    }

    public List<Editorial> listar() throws StandsException {
        return dao.listar();
    }

    private void validar(Editorial e) throws DatosInvalidosException {
        if (e.id() <= 0) {
            throw new DatosInvalidosException("el id debe ser positivo");
        }
        if (e.nombre() == null || e.nombre().isBlank()) {
            throw new DatosInvalidosException("el nombre de la editorial es obligatorio");
        }
        if (e.correo() == null || !e.correo().contains("@")) {
            throw new DatosInvalidosException("el correo no es valido");
        }
    }
}
