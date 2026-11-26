package com.hotellibre.modelo;

import java.math.BigDecimal;
import java.math.RoundingMode;

public interface ConMinibar {
    default BigDecimal calcularMinibarConIVA(BigDecimal consumo) {
        if (consumo.signum() < 0) {
            throw new IllegalArgumentException("El consumo de minibar no puede ser negativo");
        }
        return consumo.multiply(new BigDecimal("1.19")).setScale(2, RoundingMode.HALF_UP);
    }
}
