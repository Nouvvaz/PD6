package com.stands.excepciones;

public class DatosInvalidosException extends StandsException {

    public DatosInvalidosException(String motivo) {
        super("Datos no validos: " + motivo);
    }
}
