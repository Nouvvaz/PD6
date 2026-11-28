package com.stands.excepciones;

public class EntidadNoEncontradaException extends StandsException {

    private final String entidad;
    private final int id;

    public EntidadNoEncontradaException(String entidad, int id) {
        super("No existe " + entidad + " con id " + id);
        this.entidad = entidad;
        this.id = id;
    }

    public String getEntidad() {
        return entidad;
    }

    public int getId() {
        return id;
    }
}
