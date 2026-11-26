package com.hotellibre.persistencia;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public final class Conexion {
    private static final String PROPIEDAD_ARCHIVO = "hotellibre.database";
    private static final String ARCHIVO_POR_DEFECTO = "hotel.db";

    private Conexion() {
    }

    public static Connection conectar() throws SQLException {
        String archivo = System.getProperty(PROPIEDAD_ARCHIVO, ARCHIVO_POR_DEFECTO);
        Connection conexion = DriverManager.getConnection("jdbc:sqlite:" + archivo);
        try (Statement sentencia = conexion.createStatement()) {
            sentencia.execute("PRAGMA foreign_keys = ON");
            return conexion;
        } catch (SQLException excepcion) {
            try {
                conexion.close();
            } catch (SQLException cierre) {
                excepcion.addSuppressed(cierre);
            }
            throw excepcion;
        }
    }
}
