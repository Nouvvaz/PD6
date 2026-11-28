package com.stands.modelo;

import java.math.BigDecimal;
import java.time.LocalDate;

public record Reservacion(int id, int idEditorial, int idStand, LocalDate fechaInicio,
                          LocalDate fechaFin, BigDecimal costoTotal, LocalDate fechaLimite) {

    @Override
    public String toString() {
        return String.format("Reservacion %d | editorial %d | stand %d | %s a %s | total $%s | limite %s",
                id, idEditorial, idStand, fechaInicio, fechaFin, costoTotal, fechaLimite);
    }
}
