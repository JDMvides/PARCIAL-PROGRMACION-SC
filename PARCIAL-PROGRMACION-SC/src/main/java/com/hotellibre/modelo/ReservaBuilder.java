package com.hotellibre.modelo;

import com.hotellibre.excepciones.CapacidadExcedidaException;
import com.hotellibre.excepciones.FechasInvalidasException;
import com.hotellibre.excepciones.HabitacionOcupadaException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Objects;

public class ReservaBuilder {
    private String huesped;
    private Habitacion habitacion;
    private LocalDate fechaEntrada;
    private LocalDate fechaSalida;
    private int personas;
    private boolean desayuno;
    private boolean parqueadero;
    private boolean salidaTardia;
    private BigDecimal consumoMinibar = BigDecimal.ZERO;
    private Collection<Reserva> reservasExistentes = List.of();

    public ReservaBuilder conHuesped(String huesped) {
        this.huesped = huesped;
        return this;
    }

    public ReservaBuilder conHabitacion(Habitacion habitacion) {
        this.habitacion = habitacion;
        return this;
    }

    public ReservaBuilder conFechas(LocalDate entrada, LocalDate salida) {
        this.fechaEntrada = entrada;
        this.fechaSalida = salida;
        return this;
    }

    public ReservaBuilder conPersonas(int personas) {
        this.personas = personas;
        return this;
    }

    public ReservaBuilder conDesayuno() {
        this.desayuno = true;
        return this;
    }

    public ReservaBuilder conParqueadero() {
        this.parqueadero = true;
        return this;
    }

    public ReservaBuilder conSalidaTardia() {
        this.salidaTardia = true;
        return this;
    }

    public ReservaBuilder conMinibar(BigDecimal consumo) {
        this.consumoMinibar = Objects.requireNonNull(consumo);
        return this;
    }

    public ReservaBuilder conReservasExistentes(Collection<Reserva> reservas) {
        this.reservasExistentes = List.copyOf(reservas);
        return this;
    }

    public Reserva build() throws FechasInvalidasException, CapacidadExcedidaException,
            HabitacionOcupadaException {
        if (huesped == null || huesped.isBlank() || habitacion == null
                || fechaEntrada == null || fechaSalida == null) {
            throw new IllegalStateException("Faltan datos obligatorios para construir la reserva");
        }
        if (!fechaSalida.isAfter(fechaEntrada)) {
            throw new FechasInvalidasException("La salida debe ser posterior a la entrada");
        }
        if (personas < 1 || personas > habitacion.getCapacidad()) {
            throw new CapacidadExcedidaException(
                    "La cantidad de personas debe estar entre 1 y " + habitacion.getCapacidad());
        }
        if (consumoMinibar.signum() < 0) {
            throw new IllegalArgumentException("El consumo de minibar no puede ser negativo");
        }
        if (consumoMinibar.signum() > 0 && !(habitacion instanceof ConMinibar)) {
            throw new IllegalArgumentException("Esta habitación no ofrece servicio de minibar");
        }
        validarDisponibilidad();

        BigDecimal minibarConIVA = consumoMinibar.signum() == 0
                ? BigDecimal.ZERO
                : ((ConMinibar) habitacion).calcularMinibarConIVA(consumoMinibar);

        return new Reserva(huesped.trim(), habitacion, fechaEntrada, fechaSalida, personas,
                desayuno, parqueadero, salidaTardia, consumoMinibar, minibarConIVA);
    }

    private void validarDisponibilidad() throws HabitacionOcupadaException {
        for (Reserva existente : reservasExistentes) {
            boolean mismaHabitacion = existente.getHabitacion().getNumero()
                    .equals(habitacion.getNumero());
            boolean fechasSeCruzan = fechaEntrada.isBefore(existente.getFechaSalida())
                    && fechaSalida.isAfter(existente.getFechaEntrada());
            if (mismaHabitacion && fechasSeCruzan) {
                throw new HabitacionOcupadaException(
                        "La habitación " + habitacion.getNumero() + " ya está reservada en esas fechas");
            }
        }
    }
}
