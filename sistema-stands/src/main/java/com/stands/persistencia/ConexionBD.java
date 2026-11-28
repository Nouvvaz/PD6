package com.stands.persistencia;

import com.stands.excepciones.PersistenciaException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public final class ConexionBD {

    private static final String URL = "jdbc:h2:./data/stands;DB_CLOSE_DELAY=-1";
    private static final String USUARIO = "sa";
    private static final String CLAVE = "";

    private ConexionBD() {
    }

    public static Connection obtener() throws PersistenciaException {
        try {
            return DriverManager.getConnection(URL, USUARIO, CLAVE);
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo conectar a la base de datos", e);
        }
    }

    public static void inicializar() throws PersistenciaException {
        try (Connection c = obtener(); Statement st = c.createStatement()) {
            for (String sentencia : leerEsquema().split(";")) {
                if (!sentencia.isBlank()) {
                    st.execute(sentencia);
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo crear el esquema", e);
        }
    }

    public static void reiniciar() throws PersistenciaException {
        try (Connection c = obtener(); Statement st = c.createStatement()) {
            st.execute("DROP ALL OBJECTS");
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo reiniciar la base de datos", e);
        }
        inicializar();
    }

    public static String descripcion() throws PersistenciaException {
        try (Connection c = obtener()) {
            DatabaseMetaData meta = c.getMetaData();
            return meta.getDatabaseProductName() + " " + meta.getDatabaseProductVersion()
                    + " (" + meta.getURL() + ")";
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo leer la informacion de la conexion", e);
        }
    }

    private static String leerEsquema() throws PersistenciaException {
        try (InputStream in = ConexionBD.class.getResourceAsStream("/schema.sql")) {
            if (in == null) {
                throw new PersistenciaException("No se encontro schema.sql", null);
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo leer schema.sql", e);
        }
    }
}
