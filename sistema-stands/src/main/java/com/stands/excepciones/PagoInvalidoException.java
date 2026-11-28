package com.stands.excepciones;

public class PagoInvalidoException extends StandsException {

    public PagoInvalidoException(String motivo) {
        super("Pago no valido: " + motivo);
    }
}
