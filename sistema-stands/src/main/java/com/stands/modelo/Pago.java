package com.stands.modelo;

import java.math.BigDecimal;
import java.time.LocalDate;

public record Pago(int id, int idReservacion, BigDecimal monto, LocalDate fecha) {

    @Override
    public String toString() {
        return String.format("Pago %d | reservacion %d | $%s | %s", id, idReservacion, monto, fecha);
    }
}
