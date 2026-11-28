package com.stands.excepciones;

public class EntidadConDependenciasException extends StandsException {

    private final String entidad;
    private final int id;

    public EntidadConDependenciasException(String entidad, int id) {
        super(entidad + " " + id + " tiene registros relacionados y no se puede eliminar");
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
