package com.stands.modelo;

public record Stand(int id, String nombre, double area, EstadoStand estado) {

    @Override
    public String toString() {
        return String.format("Stand %d | %s | %.2f m2 | %s", id, nombre, area, estado);
    }
}
