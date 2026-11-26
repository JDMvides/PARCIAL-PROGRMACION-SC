package com.hotellibre.modelo;

import java.util.Locale;
import java.util.Objects;

public class HabitacionFactory {
    public Habitacion crear(String tipo, String numero, int piso) {
        Objects.requireNonNull(tipo, "El tipo de habitación es obligatorio");
        switch (tipo.toLowerCase(Locale.ROOT)) {
            case "suite":
                return new Suite(numero, piso);
            case "doble":
                return new Doble(numero, piso);
            case "sencilla":
                return new Sencilla(numero, piso);
            default:
                throw new IllegalArgumentException("Tipo de habitación no válido: " + tipo);
        }
    }
}
