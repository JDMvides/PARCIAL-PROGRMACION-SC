package com.hotellibre.servicio;

import com.hotellibre.excepciones.CapacidadExcedidaException;
import com.hotellibre.excepciones.FechasInvalidasException;
import com.hotellibre.excepciones.HabitacionOcupadaException;
import com.hotellibre.modelo.Reserva;
import com.hotellibre.modelo.ReservaBuilder;
import com.hotellibre.persistencia.ReservaDAO;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Objects;

public class ReservaService {
    private final ReservaDAO reservaDAO;

    public ReservaService(ReservaDAO reservaDAO) {
        this.reservaDAO = Objects.requireNonNull(reservaDAO);
    }

    public long crear(ReservaBuilder builder) throws SQLException, FechasInvalidasException,
            CapacidadExcedidaException, HabitacionOcupadaException {
        Reserva reserva = builder
                .conReservasExistentes(obtenerReservasExistentes(null))
                .build();
        return reservaDAO.guardar(reserva);
    }

    public void actualizar(long id, ReservaBuilder builder) throws SQLException,
            FechasInvalidasException, CapacidadExcedidaException, HabitacionOcupadaException {
        Reserva reserva = builder
                .conReservasExistentes(obtenerReservasExistentes(id))
                .build();
        reservaDAO.actualizar(id, reserva);
    }

    public void eliminar(long id) throws SQLException {
        reservaDAO.eliminar(id);
    }

    public List<ReservaDAO.RegistroReserva> listar() throws SQLException {
        return reservaDAO.listarTodas();
    }

    public List<ReservaDAO.RegistroReserva> consultarOcupadas(LocalDate fecha) throws SQLException {
        return reservaDAO.consultarHabitacionesOcupadas(fecha);
    }

    public List<ReservaDAO.IngresoPorTipo> consultarIngresos(YearMonth mes) throws SQLException {
        return reservaDAO.consultarIngresosAlojamiento(mes);
    }

    private List<Reserva> obtenerReservasExistentes(Long excluirId) throws SQLException {
        return reservaDAO.listarTodas().stream()
                .filter(registro -> excluirId == null || registro.id() != excluirId)
                .map(ReservaDAO.RegistroReserva::reserva)
                .toList();
    }
}
