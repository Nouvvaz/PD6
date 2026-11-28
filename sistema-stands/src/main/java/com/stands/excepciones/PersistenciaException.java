package com.stands.excepciones;

public class PersistenciaException extends StandsException {

    public PersistenciaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
