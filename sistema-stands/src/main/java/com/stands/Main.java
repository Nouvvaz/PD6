package com.stands;

import com.stands.controlador.EditorialController;
import com.stands.controlador.PagoController;
import com.stands.controlador.ReservacionController;
import com.stands.controlador.StandController;
import com.stands.excepciones.StandsException;
import com.stands.persistencia.ConexionBD;
import com.stands.persistencia.EditorialDAO;
import com.stands.persistencia.PagoDAO;
import com.stands.persistencia.ReservacionDAO;
import com.stands.persistencia.StandDAO;
import com.stands.vista.ConsolaVista;

public class Main {

    public static void main(String[] args) {
        try {
            ConexionBD.inicializar();
            System.out.println("Conexion establecida: " + ConexionBD.descripcion());
        } catch (StandsException e) {
            System.out.println("No fue posible conectar a la base de datos: " + e.getMessage());
            return;
        }

        StandDAO standDAO = new StandDAO();
        EditorialDAO editorialDAO = new EditorialDAO();
        ReservacionDAO reservacionDAO = new ReservacionDAO();
        PagoDAO pagoDAO = new PagoDAO();

        StandController stands = new StandController(standDAO);
        EditorialController editoriales = new EditorialController(editorialDAO);
        ReservacionController reservaciones =
                new ReservacionController(reservacionDAO, editorialDAO, standDAO, pagoDAO);
        PagoController pagos = new PagoController(pagoDAO, reservacionDAO);

        if (args.length > 0 && args[0].equals("--demo")) {
            try {
                new Demo(stands, editoriales, reservaciones, pagos).ejecutar();
            } catch (StandsException e) {
                System.out.println("Error en la demostracion: " + e.getMessage());
            }
            return;
        }

        new ConsolaVista(stands, editoriales, reservaciones, pagos).iniciar();
    }
}
