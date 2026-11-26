package com.hotellibre.persistencia;

import com.hotellibre.modelo.Reserva;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

public interface ReservaDAO {
    long guardar(Reserva reserva) throws SQLException;

    void actualizar(long id, Reserva reserva) throws SQLException;

    void eliminar(long id) throws SQLException;

    List<RegistroReserva> listarTodas() throws SQLException;

    List<RegistroReserva> consultarHabitacionesOcupadas(LocalDate fecha) throws SQLException;

    List<IngresoPorTipo> consultarIngresosAlojamiento(YearMonth mes) throws SQLException;

    record RegistroReserva(long id, Reserva reserva) {
    }

    record IngresoPorTipo(String tipoHabitacion, BigDecimal ingreso) {
    }
}
