package com.hotellibre;

import com.hotellibre.excepciones.CapacidadExcedidaException;
import com.hotellibre.excepciones.FechasInvalidasException;
import com.hotellibre.excepciones.HabitacionOcupadaException;
import com.hotellibre.modelo.Reserva;
import com.hotellibre.modelo.ReservaBuilder;
import com.hotellibre.modelo.Sencilla;
import com.hotellibre.persistencia.DatabaseInitializer;
import com.hotellibre.persistencia.ReservaDAO;
import com.hotellibre.persistencia.ReservaDAOImpl;
import com.hotellibre.servicio.ReservaService;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.UUID;

public final class PruebaConsola {
    private PruebaConsola() {
    }

    public static void main(String[] args) throws SQLException, IOException,
            FechasInvalidasException, CapacidadExcedidaException, HabitacionOcupadaException {
        String archivoTemporal = "hotel-pruebas-" + UUID.randomUUID() + ".db";
        System.setProperty("hotellibre.database", archivoTemporal);

        try {
            ejecutarPruebas();
        } finally {
            Files.deleteIfExists(Path.of(archivoTemporal));
        }
    }

    private static void ejecutarPruebas() throws SQLException, IOException,
            FechasInvalidasException, CapacidadExcedidaException, HabitacionOcupadaException {
        DatabaseInitializer.inicializar();
        ReservaService servicio = new ReservaService(new ReservaDAOImpl());

        ReservaBuilder builder = new ReservaBuilder()
                .conHuesped("Prueba de consola")
                .conHabitacion(new Sencilla("204", 2))
                .conFechas(LocalDate.parse("2026-11-20"), LocalDate.parse("2026-11-23"))
                .conPersonas(1)
                .conDesayuno();

        long id = servicio.crear(builder);
        try {
            Reserva reservaGuardada = servicio.listar().stream()
                    .filter(registro -> registro.id() == id)
                    .map(ReservaDAO.RegistroReserva::reserva)
                    .findFirst()
                    .orElseThrow(() -> new AssertionError("No se encontró la reserva guardada"));

            validar(reservaGuardada.getHabitacion().getTipo().equals("Sencilla"),
                    "La reserva debe reconstruirse como habitación sencilla");
            validar(reservaGuardada.calcularTotal().compareTo(new BigDecimal("435000")) == 0,
                    "El total de la reserva sencilla debe ser $435.000");

            boolean apareceComoOcupada = servicio.consultarOcupadas(
                            LocalDate.parse("2026-11-21")).stream()
                    .anyMatch(registro -> registro.id() == id);
            validar(apareceComoOcupada, "La habitación debe aparecer ocupada el 21 de noviembre");

            BigDecimal ingreso = servicio.consultarIngresos(YearMonth.of(2026, 11)).stream()
                    .filter(resultado -> resultado.tipoHabitacion().equals("Sencilla"))
                    .map(ReservaDAO.IngresoPorTipo::ingreso)
                    .findFirst()
                    .orElseThrow(() -> new AssertionError("Falta el resultado para habitación sencilla"));
            validar(ingreso.compareTo(new BigDecimal("360000")) == 0,
                    "El ingreso de alojamiento debe ser $360.000");

            servicio.actualizar(id, new ReservaBuilder()
                    .conHuesped("Reserva editada")
                    .conHabitacion(new Sencilla("204", 2))
                    .conFechas(LocalDate.parse("2026-11-20"), LocalDate.parse("2026-11-23"))
                    .conPersonas(1));
            validar(servicio.listar().stream()
                            .filter(registro -> registro.id() == id)
                            .map(ReservaDAO.RegistroReserva::reserva)
                            .map(Reserva::getHuesped)
                            .anyMatch("Reserva editada"::equals),
                    "La edición debe persistirse");

            System.out.println("Pruebas correctas: guardar, leer, consultar, calcular y editar.");
        } finally {
            servicio.eliminar(id);
        }

        validar(servicio.listar().stream().noneMatch(registro -> registro.id() == id),
                "La reserva de prueba debe eliminarse");
        System.out.println("Prueba de eliminación correcta. La base temporal se borrará.");
    }

    private static void validar(boolean condicion, String mensaje) {
        if (!condicion) {
            throw new AssertionError(mensaje);
        }
    }
}
