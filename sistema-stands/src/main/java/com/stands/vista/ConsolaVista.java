package com.stands.vista;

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
import java.util.List;
import java.util.Scanner;

public class ConsolaVista {

    private final Scanner in = new Scanner(System.in);
    private final StandController stands;
    private final EditorialController editoriales;
    private final ReservacionController reservaciones;
    private final PagoController pagos;

    public ConsolaVista(StandController stands, EditorialController editoriales,
                        ReservacionController reservaciones, PagoController pagos) {
        this.stands = stands;
        this.editoriales = editoriales;
        this.reservaciones = reservaciones;
        this.pagos = pagos;
    }

    public void iniciar() {
        int opcion;
        do {
            System.out.println("\n=== Sistema de stands ===");
            System.out.println("1. Stands");
            System.out.println("2. Editoriales");
            System.out.println("3. Reservaciones");
            System.out.println("4. Pagos");
            System.out.println("5. Probar conexion");
            System.out.println("0. Salir");
            opcion = leerInt("Opcion: ");
            switch (opcion) {
                case 1 -> menuStands();
                case 2 -> menuEditoriales();
                case 3 -> menuReservaciones();
                case 4 -> menuPagos();
                case 5 -> probarConexion();
                case 0 -> System.out.println("Hasta luego");
                default -> System.out.println("Opcion no valida");
            }
        } while (opcion != 0);
    }

    private void menuStands() {
        int op = submenu("Stands", false);
        try {
            switch (op) {
                case 1 -> {
                    stands.crear(new Stand(leerInt("ID: "), leerTexto("Nombre: "),
                            leerDouble("Area (m2): "), leerEstado()));
                    System.out.println("Stand registrado");
                }
                case 2 -> imprimir(stands.listar());
                case 3 -> System.out.println(stands.buscar(leerInt("ID: ")));
                case 4 -> {
                    stands.modificar(new Stand(leerInt("ID a modificar: "), leerTexto("Nombre: "),
                            leerDouble("Area (m2): "), leerEstado()));
                    System.out.println("Stand actualizado");
                }
                case 5 -> {
                    stands.eliminar(leerInt("ID a eliminar: "));
                    System.out.println("Stand eliminado");
                }
                default -> { }
            }
        } catch (StandsException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void menuEditoriales() {
        int op = submenu("Editoriales", false);
        try {
            switch (op) {
                case 1 -> {
                    editoriales.crear(new Editorial(leerInt("ID: "), leerTexto("Nombre: "),
                            leerTexto("Correo: ")));
                    System.out.println("Editorial registrada");
                }
                case 2 -> imprimir(editoriales.listar());
                case 3 -> System.out.println(editoriales.buscar(leerInt("ID: ")));
                case 4 -> {
                    editoriales.modificar(new Editorial(leerInt("ID a modificar: "), leerTexto("Nombre: "),
                            leerTexto("Correo: ")));
                    System.out.println("Editorial actualizada");
                }
                case 5 -> {
                    editoriales.eliminar(leerInt("ID a eliminar: "));
                    System.out.println("Editorial eliminada");
                }
                default -> { }
            }
        } catch (StandsException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void menuReservaciones() {
        int op = submenu("Reservaciones", false);
        try {
            switch (op) {
                case 1 -> {
                    reservaciones.crear(leerReservacion("ID: "));
                    System.out.println("Reservacion registrada");
                }
                case 2 -> imprimir(reservaciones.listar());
                case 3 -> System.out.println(reservaciones.buscar(leerInt("ID: ")));
                case 4 -> {
                    reservaciones.modificar(leerReservacion("ID a modificar: "));
                    System.out.println("Reservacion actualizada");
                }
                case 5 -> {
                    reservaciones.eliminar(leerInt("ID a eliminar: "));
                    System.out.println("Reservacion eliminada");
                }
                default -> { }
            }
        } catch (StandsException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void menuPagos() {
        int op = submenu("Pagos", true);
        try {
            switch (op) {
                case 1 -> {
                    pagos.registrar(leerPago("ID del pago: "));
                    System.out.println("Pago registrado");
                }
                case 2 -> imprimir(pagos.listar());
                case 3 -> System.out.println(pagos.buscar(leerInt("ID: ")));
                case 4 -> {
                    pagos.modificar(leerPago("ID del pago a modificar: "));
                    System.out.println("Pago actualizado");
                }
                case 5 -> {
                    pagos.eliminar(leerInt("ID a eliminar: "));
                    System.out.println("Pago eliminado");
                }
                case 6 -> imprimir(pagos.listarPorMes(leerInt("Anio: "), leerInt("Mes (1-12): ")));
                case 7 -> imprimir(pagos.listarPorReservacion(leerInt("ID de la reservacion: ")));
                case 8 -> System.out.println(pagos.estadoCuenta(leerInt("ID de la reservacion: ")));
                default -> { }
            }
        } catch (StandsException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void probarConexion() {
        try {
            System.out.println("Conectado a " + ConexionBD.descripcion());
        } catch (StandsException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private int submenu(String titulo, boolean conExtras) {
        System.out.println("\n--- " + titulo + " ---");
        System.out.println("1. Alta");
        System.out.println("2. Listar");
        System.out.println("3. Buscar por ID");
        System.out.println("4. Modificar");
        System.out.println("5. Baja");
        if (conExtras) {
            System.out.println("6. Pagos de un mes");
            System.out.println("7. Pagos de una reservacion");
            System.out.println("8. Estado de cuenta de una reservacion");
        }
        System.out.println("0. Regresar");
        return leerInt("Opcion: ");
    }

    private Reservacion leerReservacion(String etiquetaId) {
        return new Reservacion(leerInt(etiquetaId), leerInt("ID editorial: "), leerInt("ID stand: "),
                leerFecha("Fecha inicio (aaaa-mm-dd): "), leerFecha("Fecha fin (aaaa-mm-dd): "),
                leerDecimal("Costo total: "), leerFecha("Fecha limite de pago (aaaa-mm-dd): "));
    }

    private Pago leerPago(String etiquetaId) {
        return new Pago(leerInt(etiquetaId), leerInt("ID reservacion: "), leerDecimal("Monto: "),
                leerFecha("Fecha del pago (aaaa-mm-dd): "));
    }

    private void imprimir(List<?> lista) {
        if (lista.isEmpty()) {
            System.out.println("Sin registros");
            return;
        }
        lista.forEach(System.out::println);
    }

    private String leerTexto(String mensaje) {
        System.out.print(mensaje);
        return in.nextLine().trim();
    }

    private int leerInt(String mensaje) {
        while (true) {
            try {
                return Integer.parseInt(leerTexto(mensaje));
            } catch (NumberFormatException e) {
                System.out.println("Escribe un numero entero");
            }
        }
    }

    private double leerDouble(String mensaje) {
        while (true) {
            try {
                return Double.parseDouble(leerTexto(mensaje));
            } catch (NumberFormatException e) {
                System.out.println("Escribe un numero");
            }
        }
    }

    private BigDecimal leerDecimal(String mensaje) {
        while (true) {
            try {
                return new BigDecimal(leerTexto(mensaje));
            } catch (NumberFormatException e) {
                System.out.println("Escribe una cantidad valida");
            }
        }
    }

    private LocalDate leerFecha(String mensaje) {
        while (true) {
            try {
                return LocalDate.parse(leerTexto(mensaje));
            } catch (java.time.format.DateTimeParseException e) {
                System.out.println("Formato esperado: aaaa-mm-dd");
            }
        }
    }

    private EstadoStand leerEstado() {
        while (true) {
            try {
                return EstadoStand.valueOf(leerTexto("Estado (DISPONIBLE, RESERVADO, OCUPADO, BLOQUEADO): ")
                        .toUpperCase());
            } catch (IllegalArgumentException e) {
                System.out.println("Estado no reconocido");
            }
        }
    }
}
