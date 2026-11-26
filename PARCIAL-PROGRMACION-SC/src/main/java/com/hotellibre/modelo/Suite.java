package com.hotellibre.modelo;

import java.math.BigDecimal;

public class Suite extends Habitacion implements ConMinibar {
    private static final BigDecimal TARIFA_NOCHE = new BigDecimal("350000");
    private static final BigDecimal FACTOR_DESCUENTO = new BigDecimal("0.90");

    public Suite(String numero, int piso) {
        super(numero, piso, 4);
    }

    @Override
    public String getTipo() {
        return "Suite";
    }

    @Override
    public BigDecimal calcularTarifaNoche(int personas) {
        if (personas < 1 || personas > getCapacidad()) {
            throw new IllegalArgumentException("La suite admite de una a cuatro personas");
        }
        return TARIFA_NOCHE;
    }

    @Override
    public BigDecimal aplicarDescuentoEstadiaLarga(BigDecimal alojamiento, long noches) {
        return noches >= 5 ? alojamiento.multiply(FACTOR_DESCUENTO) : alojamiento;
    }
}

