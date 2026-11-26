package com.hotellibre.modelo;

import java.math.BigDecimal;
import java.util.Objects;

public abstract class Habitacion {
    private final String numero;
    private final int piso;
    private final int capacidad;

    protected Habitacion(String numero, int piso, int capacidad) {
        Objects.requireNonNull(numero, "El número de habitación es obligatorio");
        if (!numero.matches("\\d{3}")) {
            throw new IllegalArgumentException("El número de habitación debe tener tres dígitos");
        }
        if (piso < 1 || piso > 9 || Character.getNumericValue(numero.charAt(0)) != piso) {
            throw new IllegalArgumentException("El primer dígito del número debe coincidir con el piso");
        }
        this.numero = numero;
        this.piso = piso;
        this.capacidad = capacidad;
    }

    public String getNumero() {
        return numero;
    }

    public int getPiso() {
        return piso;
    }

    public int getCapacidad() {
        return capacidad;
    }

    public abstract String getTipo();

    public abstract BigDecimal calcularTarifaNoche(int personas);

    public BigDecimal aplicarDescuentoEstadiaLarga(BigDecimal alojamiento, long noches) {
        return alojamiento;
    }
}