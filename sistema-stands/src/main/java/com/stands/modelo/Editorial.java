package com.stands.modelo;

public record Editorial(int id, String nombre, String correo) {

    @Override
    public String toString() {
        return String.format("Editorial %d | %s | %s", id, nombre, correo);
    }
}
