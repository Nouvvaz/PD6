package com.stands.excepciones;

import java.time.LocalDate;

public class ReservacionCruzadaException extends StandsException {

    private final int idStand;

    public ReservacionCruzadaException(int idStand, LocalDate inicio, LocalDate fin) {
        super("El stand " + idStand + " ya esta reservado entre " + inicio + " y " + fin);
        this.idStand = idStand;
    }

    public int getIdStand() {
        return idStand;
    }
}
