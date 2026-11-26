package com.hotellibre;

import com.hotellibre.persistencia.DatabaseInitializer;
import com.hotellibre.persistencia.ReservaDAOImpl;
import com.hotellibre.servicio.ReservaService;
import com.hotellibre.vista.HotelVentana;

import java.io.IOException;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        try {
            DatabaseInitializer.inicializar();
        } catch (SQLException | IOException excepcion) {
            JOptionPane.showMessageDialog(
                    null,
                    "No se pudo iniciar la base de datos: " + excepcion.getMessage(),
                    "Error de inicio",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        SwingUtilities.invokeLater(() -> {
            ReservaService servicio = new ReservaService(new ReservaDAOImpl());
            HotelVentana ventana = new HotelVentana(servicio);
            ventana.setVisible(true);
        });
    }
}
