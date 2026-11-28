package com.stands;

import com.stands.controlador.EditorialController;
import com.stands.controlador.PagoController;
import com.stands.controlador.ReservacionController;
import com.stands.controlador.StandController;
import com.stands.excepciones.StandsException;
import com.stands.modelo.Editorial;
import com.stands.modelo.EstadoStand;
import com.stands.modelo.Pago;
import com.stands.modelo.Reservacion;
import com.stands.modelo.Stand;
import com.stands.persistencia.ConexionBD;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Demo {

    private final StandController stands;
    private final EditorialController editoriales;
    private final ReservacionController reservaciones;
    private final PagoController pagos;

    public Demo(StandController stands, EditorialController editoriales,
                ReservacionController reservaciones, PagoController pagos) {
        this.stands = stands;
        this.editoriales = editoriales;
        this.reservaciones = reservaciones;
        this.pagos = pagos;
    }

    public void ejecutar() throws StandsException {
        ConexionBD.reiniciar();

        titulo("Altas");
        stands.crear(new Stand(1, "A-01", 9.0, EstadoStand.DISPONIBLE));
        stands.crear(new Stand(2, "A-02", 12.5, EstadoStand.DISPONIBLE));
        editoriales.crear(new Editorial(1, "Editorial Sol", "contacto@sol.mx"));
        editoriales.crear(new Editorial(2, "Letras del Sur", "ventas@letrassur.mx"));
        reservaciones.crear(new Reservacion(1, 1, 1, LocalDate.of(2026, 12, 10),
                LocalDate.of(2026, 12, 14), new BigDecimal("6000.00"), LocalDate.of(2026, 12, 1)));
        reservaciones.crear(new Reservacion(2, 2, 2, LocalDate.of(2026, 12, 10),
                LocalDate.of(2026, 12, 14), new BigDecimal("8000.00"), LocalDate.of(2026, 12, 5)));
        System.out.println("Stands, editoriales y reservaciones registrados");

        titulo("Pagos parciales");
        pagos.registrar(new Pago(1, 1, new BigDecimal("2000.00"), LocalDate.of(2026, 11, 5)));
        pagos.registrar(new Pago(2, 1, new BigDecimal("1500.00"), LocalDate.of(2026, 11, 20)));
        pagos.registrar(new Pago(3, 2, new BigDecimal("3000.00"), LocalDate.of(2026, 12, 2)));
        pagos.registrar(new Pago(4, 1, new BigDecimal("1000.00"), LocalDate.of(2026, 12, 1)));

        titulo("Pagos de noviembre 2026");
        pagos.listarPorMes(2026, 11).forEach(System.out::println);

        titulo("Pagos de la reservacion 1");
        pagos.listarPorReservacion(1).forEach(System.out::println);
        System.out.println(pagos.estadoCuenta(1));

        titulo("Casos que lanzan excepciones");
        intentar(() -> stands.crear(new Stand(1, "A-01 bis", 5.0, EstadoStand.DISPONIBLE)));
        intentar(() -> stands.eliminar(99));
        intentar(() -> editoriales.eliminar(1));
        intentar(() -> reservaciones.crear(new Reservacion(3, 2, 1, LocalDate.of(2026, 12, 12),
                LocalDate.of(2026, 12, 16), new BigDecimal("5000.00"), LocalDate.of(2026, 12, 1))));
        intentar(() -> pagos.registrar(new Pago(5, 1, new BigDecimal("5000.00"), LocalDate.of(2026, 11, 25))));
        intentar(() -> pagos.registrar(new Pago(6, 2, new BigDecimal("500.00"), LocalDate.of(2026, 12, 20))));
        intentar(() -> pagos.registrar(new Pago(7, 8, new BigDecimal("500.00"), LocalDate.of(2026, 11, 25))));
    }

    private void titulo(String texto) {
        System.out.println("\n>> " + texto);
    }

    private void intentar(Accion accion) {
        try {
            accion.ejecutar();
        } catch (StandsException e) {
            System.out.println(e.getClass().getSimpleName() + ": " + e.getMessage());
        }
    }

    @FunctionalInterface
    private interface Accion {
        void ejecutar() throws StandsException;
    }
}
