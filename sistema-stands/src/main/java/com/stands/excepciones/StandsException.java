package com.stands.excepciones;

public class StandsException extends Exception {

    public StandsException(String mensaje) {
        super(mensaje);
    }

    public StandsException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
