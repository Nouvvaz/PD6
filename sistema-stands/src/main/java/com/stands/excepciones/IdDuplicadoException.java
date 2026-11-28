package com.stands.excepciones;

public class IdDuplicadoException extends StandsException {

    private final String entidad;
    private final int id;

    public IdDuplicadoException(String entidad, int id) {
        super("Ya existe " + entidad + " con id " + id);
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
