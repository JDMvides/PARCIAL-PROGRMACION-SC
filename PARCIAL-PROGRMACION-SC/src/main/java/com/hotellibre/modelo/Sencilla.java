package com.hotellibre.modelo;

import java.math.BigDecimal;

public class Sencilla extends Habitacion {
    private static final BigDecimal TARIFA_NOCHE = new BigDecimal("120000");

    public Sencilla(String numero, int piso) {
        super(numero, piso, 1);
    }

    @Override
    public String getTipo() {
        return "Sencilla";
    }

    @Override
    public BigDecimal calcularTarifaNoche(int personas) {
        if (personas != 1) {
            throw new IllegalArgumentException("La habitación sencilla admite una persona");
        }
        return TARIFA_NOCHE;
    }
}