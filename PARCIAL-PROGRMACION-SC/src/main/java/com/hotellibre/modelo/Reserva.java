package com.hotellibre.modelo;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Month;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

public class Reserva {
    private final String huesped;
    private final Habitacion habitacion;
    private final LocalDate fechaEntrada;
    private final LocalDate fechaSalida;
    private final int personas;
    private final boolean desayuno;
    private final boolean parqueadero;
    private final boolean salidaTardia;
    private final BigDecimal consumoMinibar;
    private final BigDecimal minibarConIVA;

    Reserva(String huesped, Habitacion habitacion, LocalDate fechaEntrada, LocalDate fechaSalida,
            int personas, boolean desayuno, boolean parqueadero, boolean salidaTardia,
            BigDecimal consumoMinibar, BigDecimal minibarConIVA) {
        this.huesped = huesped;
        this.habitacion = Objects.requireNonNull(habitacion);
        this.fechaEntrada = Objects.requireNonNull(fechaEntrada);
        this.fechaSalida = Objects.requireNonNull(fechaSalida);
        this.personas = personas;
        this.desayuno = desayuno;
        this.parqueadero = parqueadero;
        this.salidaTardia = salidaTardia;
        this.consumoMinibar = consumoMinibar;
        this.minibarConIVA = minibarConIVA;
    }

    public String getHuesped() {
        return huesped;
    }

    public Habitacion getHabitacion() {
        return habitacion;
    }

    public LocalDate getFechaEntrada() {
        return fechaEntrada;
    }

    public LocalDate getFechaSalida() {
        return fechaSalida;
    }

    public int getPersonas() {
        return personas;
    }

    public boolean tieneDesayuno() {
        return desayuno;
    }

    public boolean tieneParqueadero() {
        return parqueadero;
    }

    public boolean tieneSalidaTardia() {
        return salidaTardia;
    }

    public BigDecimal getConsumoMinibar() {
        return consumoMinibar;
    }

    public BigDecimal getMinibarConIVA() {
        return minibarConIVA;
    }

    public long getNoches() {
        return ChronoUnit.DAYS.between(fechaEntrada, fechaSalida);
    }

    public BigDecimal calcularAlojamiento() {
        return calcularAlojamientoEntre(fechaEntrada, fechaSalida);
    }

    public BigDecimal calcularAlojamientoEnMes(YearMonth mes) {
        Objects.requireNonNull(mes, "El mes es obligatorio");
        LocalDate inicioMes = mes.atDay(1);
        LocalDate finMes = mes.plusMonths(1).atDay(1);
        LocalDate desde = fechaEntrada.isAfter(inicioMes) ? fechaEntrada : inicioMes;
        LocalDate hasta = fechaSalida.isBefore(finMes) ? fechaSalida : finMes;
        return calcularAlojamientoEntre(desde, hasta);
    }

    private BigDecimal calcularAlojamientoEntre(LocalDate desde, LocalDate hasta) {
        BigDecimal subtotal = BigDecimal.ZERO;
        for (LocalDate noche = desde; noche.isBefore(hasta); noche = noche.plusDays(1)) {
            BigDecimal tarifa = habitacion.calcularTarifaNoche(personas);
            if (esTemporadaAlta(noche)) {
                tarifa = tarifa.multiply(new BigDecimal("1.25"));
            }
            subtotal = subtotal.add(tarifa);
        }
        return habitacion.aplicarDescuentoEstadiaLarga(subtotal, getNoches());
    }

    public BigDecimal calcularOpcionales() {
        BigDecimal total = BigDecimal.ZERO;
        if (desayuno) {
            total = total.add(new BigDecimal("25000")
                    .multiply(BigDecimal.valueOf(personas))
                    .multiply(BigDecimal.valueOf(getNoches())));
        }
        if (parqueadero) {
            total = total.add(new BigDecimal("15000").multiply(BigDecimal.valueOf(getNoches())));
        }
        if (salidaTardia) {
            total = total.add(new BigDecimal("50000"));
        }
        return total;
    }

    public BigDecimal calcularTotal() {
        return calcularAlojamiento().add(calcularOpcionales()).add(minibarConIVA);
    }

    private boolean esTemporadaAlta(LocalDate fecha) {
        boolean desde15Diciembre = fecha.getMonth() == Month.DECEMBER && fecha.getDayOfMonth() >= 15;
        boolean hasta15Enero = fecha.getMonth() == Month.JANUARY && fecha.getDayOfMonth() <= 15;
        return desde15Diciembre || hasta15Enero;
    }
}
