package com.hotellibre.persistencia;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public final class DatabaseInitializer {
    private DatabaseInitializer() {
    }

    public static void inicializar() throws SQLException, IOException {
        try (Connection conexion = Conexion.conectar();
             Statement sentencia = conexion.createStatement();
             InputStream flujo = DatabaseInitializer.class.getResourceAsStream("/database.sql")) {
            if (flujo == null) {
                throw new IOException("No se encontró database.sql");
            }

            String script = new String(flujo.readAllBytes(), StandardCharsets.UTF_8);
            for (String instruccion : script.split(";")) {
                if (!instruccion.trim().isEmpty()) {
                    sentencia.execute(instruccion);
                }
            }
        }
    }
}
