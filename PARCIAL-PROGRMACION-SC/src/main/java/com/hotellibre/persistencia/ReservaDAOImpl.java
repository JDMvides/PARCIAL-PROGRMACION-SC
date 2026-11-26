package com.hotellibre.persistencia;

import com.hotellibre.excepciones.CapacidadExcedidaException;
import com.hotellibre.excepciones.FechasInvalidasException;
import com.hotellibre.excepciones.HabitacionOcupadaException;
import com.hotellibre.modelo.Habitacion;
import com.hotellibre.modelo.HabitacionFactory;
import com.hotellibre.modelo.Reserva;
import com.hotellibre.modelo.ReservaBuilder;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class ReservaDAOImpl implements ReservaDAO {
    private static final String SELECT_BASE = """
            SELECT r.id, r.huesped, r.fecha_entrada, r.fecha_salida, r.personas,
                   r.desayuno, r.parqueadero, r.salida_tardia, r.minibar,
                   h.numero, h.piso, h.tipo
            FROM reservas r
            JOIN habitaciones h ON h.numero = r.habitacion_numero
            """;

    private static final String INSERT_SQL = """
            INSERT INTO reservas (
                huesped, habitacion_numero, fecha_entrada, fecha_salida, personas,
                desayuno, parqueadero, salida_tardia, minibar
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

    private static final String UPDATE_SQL = """
            UPDATE reservas
            SET huesped = ?, habitacion_numero = ?, fecha_entrada = ?, fecha_salida = ?,
                personas = ?, desayuno = ?, parqueadero = ?, salida_tardia = ?, minibar = ?
            WHERE id = ?
            """;

    private final HabitacionFactory habitacionFactory;

    public ReservaDAOImpl() {
        this(new HabitacionFactory());
    }

    ReservaDAOImpl(HabitacionFactory habitacionFactory) {
        this.habitacionFactory = Objects.requireNonNull(habitacionFactory);
    }

    @Override
    public long guardar(Reserva reserva) throws SQLException {
        Objects.requireNonNull(reserva, "La reserva es obligatoria");
        try (Connection conexion = Conexion.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(INSERT_SQL)) {
            asignarDatos(sentencia, reserva);
            sentencia.executeUpdate();
            try (PreparedStatement consultaId = conexion.prepareStatement("SELECT last_insert_rowid()");
                 ResultSet resultado = consultaId.executeQuery()) {
                if (!resultado.next()) {
                    throw new SQLException("No fue posible obtener el ID de la reserva guardada");
                }
                return resultado.getLong(1);
            }
        }
    }

    @Override
    public void actualizar(long id, Reserva reserva) throws SQLException {
        Objects.requireNonNull(reserva, "La reserva es obligatoria");
        try (Connection conexion = Conexion.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(UPDATE_SQL)) {
            int siguienteIndice = asignarDatos(sentencia, reserva);
            sentencia.setLong(siguienteIndice, id);
            if (sentencia.executeUpdate() == 0) {
                throw new SQLException("No existe una reserva con el ID " + id);
            }
        }
    }

    @Override
    public void eliminar(long id) throws SQLException {
        try (Connection conexion = Conexion.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(
                     "DELETE FROM reservas WHERE id = ?")) {
            sentencia.setLong(1, id);
            if (sentencia.executeUpdate() == 0) {
                throw new SQLException("No existe una reserva con el ID " + id);
            }
        }
    }

    @Override
    public List<RegistroReserva> listarTodas() throws SQLException {
        return consultarReservas(SELECT_BASE + " ORDER BY r.id", List.of());
    }

    @Override
    public List<RegistroReserva> consultarHabitacionesOcupadas(LocalDate fecha) throws SQLException {
        Objects.requireNonNull(fecha, "La fecha es obligatoria");
        String consulta = SELECT_BASE + """
                WHERE r.fecha_entrada <= ? AND r.fecha_salida > ?
                ORDER BY h.numero
                """;
        return consultarReservas(consulta, List.of(fecha.toString(), fecha.toString()));
    }

    @Override
    public List<IngresoPorTipo> consultarIngresosAlojamiento(YearMonth mes) throws SQLException {
        Objects.requireNonNull(mes, "El mes es obligatorio");
        LocalDate inicio = mes.atDay(1);
        LocalDate fin = mes.plusMonths(1).atDay(1);
        String consulta = SELECT_BASE + """
                WHERE r.fecha_entrada < ? AND r.fecha_salida > ?
                ORDER BY h.tipo, r.id
                """;
        List<RegistroReserva> reservas = consultarReservas(
                consulta, List.of(fin.toString(), inicio.toString()));

        Map<String, BigDecimal> ingresos = new LinkedHashMap<>();
        ingresos.put("Sencilla", BigDecimal.ZERO);
        ingresos.put("Doble", BigDecimal.ZERO);
        ingresos.put("Suite", BigDecimal.ZERO);
        for (RegistroReserva registro : reservas) {
            Reserva reserva = registro.reserva();
            String tipo = reserva.getHabitacion().getTipo();
            ingresos.merge(tipo, reserva.calcularAlojamientoEnMes(mes), BigDecimal::add);
        }
        return ingresos.entrySet().stream()
                .map(entrada -> new IngresoPorTipo(entrada.getKey(), entrada.getValue()))
                .toList();
    }

    private List<RegistroReserva> consultarReservas(String consulta, List<String> parametros)
            throws SQLException {
        try (Connection conexion = Conexion.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(consulta)) {
            for (int indice = 0; indice < parametros.size(); indice++) {
                sentencia.setString(indice + 1, parametros.get(indice));
            }
            try (ResultSet resultado = sentencia.executeQuery()) {
                List<RegistroReserva> reservas = new ArrayList<>();
                while (resultado.next()) {
                    reservas.add(mapearReserva(resultado));
                }
                return reservas;
            }
        }
    }

    private RegistroReserva mapearReserva(ResultSet resultado) throws SQLException {
        long id = resultado.getLong("id");
        try {
            Habitacion habitacion = habitacionFactory.crear(
                    resultado.getString("tipo"),
                    resultado.getString("numero"),
                    resultado.getInt("piso"));
            ReservaBuilder builder = new ReservaBuilder()
                    .conHuesped(resultado.getString("huesped"))
                    .conHabitacion(habitacion)
                    .conFechas(
                            LocalDate.parse(resultado.getString("fecha_entrada")),
                            LocalDate.parse(resultado.getString("fecha_salida")))
                    .conPersonas(resultado.getInt("personas"))
                    .conMinibar(resultado.getBigDecimal("minibar"));
            if (resultado.getInt("desayuno") != 0) {
                builder.conDesayuno();
            }
            if (resultado.getInt("parqueadero") != 0) {
                builder.conParqueadero();
            }
            if (resultado.getInt("salida_tardia") != 0) {
                builder.conSalidaTardia();
            }
            return new RegistroReserva(id, builder.build());
        } catch (FechasInvalidasException | CapacidadExcedidaException
                 | HabitacionOcupadaException | DateTimeException | IllegalArgumentException
                 | IllegalStateException excepcion) {
            throw new SQLException("La reserva almacenada con ID " + id + " no es válida", excepcion);
        }
    }

    private int asignarDatos(PreparedStatement sentencia, Reserva reserva) throws SQLException {
        sentencia.setString(1, reserva.getHuesped());
        sentencia.setString(2, reserva.getHabitacion().getNumero());
        sentencia.setString(3, reserva.getFechaEntrada().toString());
        sentencia.setString(4, reserva.getFechaSalida().toString());
        sentencia.setInt(5, reserva.getPersonas());
        sentencia.setInt(6, reserva.tieneDesayuno() ? 1 : 0);
        sentencia.setInt(7, reserva.tieneParqueadero() ? 1 : 0);
        sentencia.setInt(8, reserva.tieneSalidaTardia() ? 1 : 0);
        sentencia.setBigDecimal(9, reserva.getConsumoMinibar());
        return 10;
    }
}
