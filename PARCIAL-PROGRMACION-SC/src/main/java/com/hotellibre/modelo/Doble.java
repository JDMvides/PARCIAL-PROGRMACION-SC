package com.hotellibre.modelo;

import java.math.BigDecimal;

public class Doble extends Habitacion implements ConMinibar {
    private static final BigDecimal TARIFA_BASE = new BigDecimal("180000");
    private static final BigDecimal RECARGO_TERCERA_PERSONA = new BigDecimal("40000");

    public Doble(String numero, int piso) {
        super(numero, piso, 3);
    }

    @Override
    public String getTipo() {
        return "Doble";
    }

    @Override
    public BigDecimal calcularTarifaNoche(int personas) {
        if (personas < 1 || personas > getCapacidad()) {
            throw new IllegalArgumentException("La habitación doble admite de una a tres personas");
        }
        return personas == 3 ? TARIFA_BASE.add(RECARGO_TERCERA_PERSONA) : TARIFA_BASE;
    }
}

