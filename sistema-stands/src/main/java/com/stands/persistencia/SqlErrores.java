package com.stands.persistencia;

import com.stands.excepciones.EntidadConDependenciasException;
import com.stands.excepciones.IdDuplicadoException;
import com.stands.excepciones.PersistenciaException;
import com.stands.excepciones.StandsException;

import java.sql.SQLException;

final class SqlErrores {

    private SqlErrores() {
    }

    static StandsException traducir(SQLException e, String entidad, int id) {
        String estado = e.getSQLState();
        if ("23505".equals(estado)) {
            return new IdDuplicadoException(entidad, id);
        }
        if ("23503".equals(estado)) {
            return new EntidadConDependenciasException(entidad, id);
        }
        return new PersistenciaException("Error de base de datos en " + entidad, e);
    }
}
